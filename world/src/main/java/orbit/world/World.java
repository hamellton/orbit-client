package orbit.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import orbit.protocol.Packet;
import orbit.protocol.gen.AddBoxCommand;
import orbit.protocol.gen.AddOreCommand;
import orbit.protocol.gen.AssetCreateCommand;
import orbit.protocol.gen.AssetRemoveCommand;
import orbit.protocol.gen.AttackAbortLaserCommand;
import orbit.protocol.gen.AttackHitCommand;
import orbit.protocol.gen.AttackHitNoLockCommand;
import orbit.protocol.gen.AttackLaserRunCommand;
import orbit.protocol.gen.AttributeCreditsUpdateCommand;
import orbit.protocol.gen.AttributeHitpointUpdateCommand;
import orbit.protocol.gen.AttributeLevelUpUpdateCommand;
import orbit.protocol.gen.AttributeOreCountUpdateCommand;
import orbit.protocol.gen.AttributeShieldUpdateCommand;
import orbit.protocol.gen.AttributeShipSpeedUpdateCommand;
import orbit.protocol.gen.BeaconCommand;
import orbit.protocol.gen.CloakDeviceActivityModule;
import orbit.protocol.gen.GroupCloseCommand;
import orbit.protocol.gen.GroupInitializationCommand;
import orbit.protocol.gen.GroupMemberInitializationCommand;
import orbit.protocol.gen.GroupMemberUpdateCommand;
import orbit.protocol.gen.HealthModule;
import orbit.protocol.gen.HitpointInfoCommand;
import orbit.protocol.gen.InventoryItemUpdatedCommand;
import orbit.protocol.gen.JumpInitiatedCommand;
import orbit.protocol.gen.JumpgateCreateCommand;
import orbit.protocol.gen.KillScreenOptionModule;
import orbit.protocol.gen.KillScreenPostCommand;
import orbit.protocol.gen.KillScreenUpdateCommand;
import orbit.protocol.gen.LegacyModule;
import orbit.protocol.gen.LevelModule;
import orbit.protocol.gen.LocationModule;
import orbit.protocol.gen.MapAddPOICommand;
import orbit.protocol.gen.MapAssetActionAvailableCommand;
import orbit.protocol.gen.MapRemovePOICommand;
import orbit.protocol.gen.MemberLoggedOutModule;
import orbit.protocol.gen.MenuCategoryInitializationCommand;
import orbit.protocol.gen.MenuInitializationCommand;
import orbit.protocol.gen.MenuItemCooldownGroupTimerCommand;
import orbit.protocol.gen.MenuItemInitializationCommand;
import orbit.protocol.gen.MenuItemStatusCommand;
import orbit.protocol.gen.MenuItemTimerCommand;
import orbit.protocol.gen.MoveCommand;
import orbit.protocol.gen.MoveRequest;
import orbit.protocol.gen.OreCountModule;
import orbit.protocol.gen.PetActivationCommand;
import orbit.protocol.gen.PetDeactivationCommand;
import orbit.protocol.gen.PetFuelUpdateCommand;
import orbit.protocol.gen.PetGearSelectCommand;
import orbit.protocol.gen.PetHeatUpdateCommand;
import orbit.protocol.gen.PetHeroActivationCommand;
import orbit.protocol.gen.PetHitpointsUpdateCommand;
import orbit.protocol.gen.PetInitializationCommand;
import orbit.protocol.gen.PetLevelUpdateCommand;
import orbit.protocol.gen.PetShieldUpdateCommand;
import orbit.protocol.gen.PetStatusCommand;
import orbit.protocol.gen.PlayerAttributeModule;
import orbit.protocol.gen.ReloginCommand;
import orbit.protocol.gen.RemoveCollectableCommand;
import orbit.protocol.gen.ShipCreateCommand;
import orbit.protocol.gen.ShipDeselectionCommand;
import orbit.protocol.gen.ShipDestroyedCommand;
import orbit.protocol.gen.ShipInitializationCommand;
import orbit.protocol.gen.ShipRemoveCommand;
import orbit.protocol.gen.ShipSelectionCommand;
import orbit.protocol.gen.SlotBarInitializationCommand;
import orbit.protocol.gen.SlotInfoCommand;
import orbit.protocol.gen.TimerStateModule;
import orbit.protocol.gen.UserSettingsCommand;
import orbit.world.WorldSnapshot.Asset;
import orbit.world.WorldSnapshot.Beacon;
import orbit.world.WorldSnapshot.Collectable;
import orbit.world.WorldSnapshot.CollectableKind;
import orbit.world.WorldSnapshot.Group;
import orbit.world.WorldSnapshot.Member;
import orbit.world.WorldSnapshot.Portal;
import orbit.world.WorldSnapshot.ShipKind;
import orbit.world.WorldSnapshot.Zone;

/**
 * State of the map as the client knows it, built from server packets ({@link #apply}) and from
 * the hero's own movement requests ({@link #applyOutgoing}): the server does not send
 * {@code MoveCommand} for the hero, the client moves it and the server confirms the position
 * about once a second in {@code BeaconCommand}.
 *
 * <p>Thread-safe: one thread feeds packets, any thread may take {@link #snapshot}s.
 */
public final class World {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(World.class);

    private static final class ShipState {
        final int id;
        ShipKind kind;
        String name = "";
        String typeId = "";
        int factionId;
        int clanId;
        String clanTag = "";
        int relation;
        boolean cloaked;
        int ownerId;
        Motion motion;
        Health health = Health.UNKNOWN;
        int attackTargetId;
        boolean lockedByOther;
        /** Shot at to no avail until then (nanos): the client's INVINCIBILITY effect, commonly called NPC_ISH / ISH. */
        long invincibleUntil = Long.MIN_VALUE;

        ShipState(int id, ShipKind kind, Motion motion) {
            this.id = id;
            this.kind = kind;
            this.motion = motion;
        }
    }

    private static final class HeroState {
        int id;
        String name = "";
        String shipType = "";
        int mapId;
        Motion motion = Motion.at(0, 0, 0);
        int speed;
        Health health = Health.UNKNOWN;
        int factionId;
        int clanId;
        int level;
        double credits;
        double uridium;
        double experience;
        double honor;
        int cargoFree = -1;
        int cargoMax = -1;
        int config;
        int enemyWarning = -1;
        /** The client's minimap zoom ({@code WindowSettingsModule.minmapScale}); 8 is the client's default. */
        int minimapScale = 8;
        boolean premium;
        boolean cloaked;
        boolean alive = true;
        int selectedId;
        int attackTargetId;
        int petId;
        Beacon beacon = Beacon.NONE;
        /** {@code DroneFormationChangeCommand.selectedFormationId} of the hero, -1 before the server says. */
        int formation = -1;
        /** When the server last reported the hero's formation. */
        long formationNanos;
    }

    /** Distance between the predicted and the reported hero position that counts as a jump. */
    static final double BEACON_JUMP = 1_000;

    /** A ship that hit the hero within this time still counts as attacking it. */
    static final long ATTACKER_MEMORY_NANOS = 5_000_000_000L;

    private final HeroState hero = new HeroState();
    /** Attacker id → last time it hit the hero (lasers, rockets, area hits). */
    private final Map<Integer, Long> heroHitBy = new HashMap<>();
    private final Map<Integer, ShipState> ships = new HashMap<>();
    private final Map<String, Collectable> collectables = new LinkedHashMap<>();
    private final Map<Integer, Portal> portals = new LinkedHashMap<>();
    private final Map<Integer, Asset> assets = new LinkedHashMap<>();
    private final Map<String, Zone> zones = new LinkedHashMap<>();
    private boolean zonesReady;
    private Group group = Group.NONE;
    private WorldSnapshot.Pet pet = WorldSnapshot.Pet.NONE;
    /** Map assets (portals, stations…) whose action the server currently offers: id → since when. */
    private final Map<Integer, Long> activatable = new LinkedHashMap<>();
    /** Map of a jump the server has started ({@code JumpInitiatedCommand}), 0 if none. */
    private int jumpingTo;
    /** The kill screen while the hero is destroyed, {@code null} otherwise. */
    private WorldSnapshot.Death death;
    private final Map<String, WorldSnapshot.Item> items = new LinkedHashMap<>();
    /** Items placed on the slot bars (keys 1–0 and the extra bars). */
    private final java.util.Set<String> slotItems = new java.util.LinkedHashSet<>();
    /** Per slot bar its slots: slot id → item ({@code ""} empty), from the menu's slot bars. */
    private final Map<String, Map<Integer, String>> slotBars = new java.util.LinkedHashMap<>();
    private final Map<Integer, Double> ores = new LinkedHashMap<>();
    private long oresNanos;
    private long loginNanos;
    /** Our {@code LoginRequest} went out since the last {@code ShipInitializationCommand}: a new connection. */
    private boolean newConnection = true;
    /** The lab's enrichment (kept over map changes: the ship's). */
    private WorldSnapshot.Lab lab = WorldSnapshot.Lab.NONE;
    /** The trade window's prices (the ores it buys) and when they came; the pet trade pod's window. */
    private final Map<Integer, Integer> tradePrices = new LinkedHashMap<>();
    private long tradeNanos;
    private long petTradeNanos;
    private final Map<String, Double> resources = new LinkedHashMap<>();
    private final Map<String, Integer> bootyKeys = new LinkedHashMap<>();

    /** Applies a packet received from the server at {@code nanos} ({@code System.nanoTime()}). */
    public synchronized void apply(Packet packet, long nanos) {
        if (quests.apply(packet, nanos)) {
            return;
        }
        switch (packet) {
            case ShipInitializationCommand p -> {
                hpLink = false; // a new map or login: the link's end may have been sent to the old one
                initHero(p, nanos);
            }
            case orbit.protocol.gen.CPUInitializationCommand p -> jumpCpuEquipped = p.advancedJumpCPUEquipped;
            case orbit.protocol.gen.DroneFormationChangeCommand p when p.uid == hero.id && hero.id != 0 -> {
                hero.formation = p.selectedFormationId;
                hero.formationNanos = nanos;
            }
            case ReloginCommand p -> clearMap();
            case orbit.protocol.gen.POIReadyCommand p -> zonesReady = true; // the client assembles the map's zones on it
            case BeaconCommand p -> beacon(p, nanos);
            case ShipCreateCommand p -> createShip(p, nanos);
            case MoveCommand p -> moveShip(p, nanos);
            case ShipRemoveCommand p -> removeShip(p.userId);
            case ShipDestroyedCommand p -> destroyed(p.destroyedUserId, nanos);
            case PetHeroActivationCommand p -> {
                hpLink = false; // a pet launched anew: no link running (its end may have come while it was in)
                activatePet(p.petId, p.ownerId, p.petName, p.factionId, p.clanId, p.clanTag, 0, p.x, p.y, nanos);
                pet = pet(true, pet.alive() || pet.id() == 0, pet.hasFuel(), true, p.petId, p.petName, p.petLevel,
                        pet.health(), pet.fuel(), pet.fuelMax(), pet.heat(), pet.heatMax(), pet.gear());
            }
            case PetInitializationCommand p -> pet = pet(p.hasPet, p.petIsAlive, p.hasFuel, pet.active() && p.petIsAlive,
                    pet.id(), pet.name(), pet.level(), pet.health(), pet.fuel(), pet.fuelMax(), pet.heat(), pet.heatMax(),
                    pet.gear());
            case PetHitpointsUpdateCommand p -> pet = withPetHealth(pet.health().withHp(p.hitpointsNow, p.hitpointsMax));
            case PetShieldUpdateCommand p -> pet = withPetHealth(pet.health().withShield(p.petShieldNow, p.petShieldMax));
            case PetFuelUpdateCommand p -> pet = pet(pet.owned(), pet.alive(), p.petFuelNow > 0, pet.active(), pet.id(),
                    pet.name(), pet.level(), pet.health(), p.petFuelNow, p.petFuelMax, pet.heat(), pet.heatMax(), pet.gear());
            case PetHeatUpdateCommand p -> pet = pet(pet.owned(), pet.alive(), pet.hasFuel(), pet.active(), pet.id(),
                    pet.name(), pet.level(), pet.health(), pet.fuel(), pet.fuelMax(), p.petHeatAmount, p.petHeatAmountMax,
                    pet.gear());
            case PetGearSelectCommand p -> {
                pet = pet(pet.owned(), pet.alive(), pet.hasFuel(), pet.active(), pet.id(),
                        pet.name(), pet.level(), pet.health(), pet.fuel(), pet.fuelMax(), pet.heat(), pet.heatMax(),
                        p.gearType != null ? p.gearType.typeValue : -1);
                pet = petWith(nanos, pet.gears(), pet.repairCost(), pet.comboRepair());
            }
            case orbit.protocol.gen.PetGearResetCommand p -> pet = petWith(pet.gearNanos(), Set.of(), pet.repairCost(),
                    pet.comboRepair());
            case orbit.protocol.gen.PetGearAddCommand p when p.gearType != null && p.enabled -> {
                Set<Integer> g = new HashSet<>(pet.gears());
                g.add((int) p.gearType.typeValue);
                pet = petWith(pet.gearNanos(), g, pet.repairCost(), pet.comboRepair());
            }
            case orbit.protocol.gen.PetGearRemoveCommand p when p.gearType != null -> {
                Set<Integer> g = new HashSet<>(pet.gears());
                g.remove((int) p.gearType.typeValue);
                pet = petWith(pet.gearNanos(), g, pet.repairCost(), pet.comboRepair());
            }
            // destroyed or repaired: the old hit points no longer hold (live 2026-11-15: «5 %» kept after a kamikaze
            // blast and the repair — the next blast came with a full pet, no kill)
            case orbit.protocol.gen.PetIsDestroyedCommand p -> pet = pet(pet.owned(), false, pet.hasFuel(), false, pet.id(),
                    pet.name(), pet.level(), Health.UNKNOWN, pet.fuel(), pet.fuelMax(), pet.heat(), pet.heatMax(), pet.gear());
            case orbit.protocol.gen.PetRepairCompleteCommand p -> {
                pet = pet(pet.owned(), true, pet.hasFuel(), pet.active(), pet.id(),
                        pet.name(), pet.level(), Health.UNKNOWN, pet.fuel(), pet.fuelMax(), pet.heat(), pet.heatMax(), pet.gear());
                pet = petWith(pet.gearNanos(), pet.gears(), -1, pet.comboRepair());
            }
            case orbit.protocol.gen.PetUIRepairButtonCommand p -> pet = petWith(pet.gearNanos(), pet.gears(),
                    p.enabled ? p.repairCosts : -1, pet.comboRepair());
            case orbit.protocol.gen.PetOutOfFuelCommand p -> pet = pet(pet.owned(), pet.alive(), false, pet.active(), pet.id(),
                    pet.name(), pet.level(), pet.health(), pet.fuel(), pet.fuelMax(), pet.heat(), pet.heatMax(), pet.gear());
            // a point in the map's corner is «nothing found» (live 2026-11-11: the bot flew to the corner after it;
            // the log showed 0/0 in hundreds, so not exactly zero), no NPC stands there
            case orbit.protocol.gen.PetLocatorGearInitializationCommand p -> {
                if (!p.possibleTargetValues.equals(pet.locatorTargets())) {
                    log.info("Locator: targets on map {}", p.possibleTargetValues);
                }
                pet = petTargets(p.possibleTargetValues, nanos);
            }
            case orbit.protocol.gen.PetGearLocatorUpdate p -> {
                if (p.x < LOCATOR_CORNER && p.y < LOCATOR_CORNER) {
                    if (pet.locatorNanos() != 0) {
                        log.info("Locator: target not found (the game sent point {}/{} — that is «nothing»)", p.x, p.y);
                    }
                    pet = petLocator(0, 0, 0, nanos);
                } else {
                    pet = petLocator(p.x, p.y, nanos);
                }
            }
            case orbit.protocol.gen.PetBuffCommand p when p.effectId == 6 -> pet = petWith(pet.gearNanos(), pet.gears(),
                    pet.repairCost(), p.effectAction == 0);
            // the HP Link gear's cooldown (the client's PetAssembly: buff PET_HP_LINK_GEAR 9, its seconds the parameter)
            case orbit.protocol.gen.PetBuffCommand p when p.effectId == 9 -> hpLinkReadyNanos = p.effectAction == 0
                    && !p.addingParameters.isEmpty() ? nanos + p.addingParameters.getFirst() * 1_000_000_000L : 0;
            // the HP Link working (the client: VISUALMODIFIER_HP_LINK on the pet or the hero, the other end its attribute)
            case orbit.protocol.gen.VisualModifierCommand p
                    when p.modifier == orbit.protocol.gen.VisualModifierCommand.VISUALMODIFIER_HP_LINK
                    && (p.userId == pet.id() || p.userId == hero.id || p.attribute == hero.id) -> hpLink = p.activated;
            // the invincibility shield as the server sends it now (the client's VisualModifierHandler turns modifier 33
            // into «fx|start|INVINCIBILITY»; live 2026-11-22 on int1 the Devourer ζ25 wore it, no text command came)
            case orbit.protocol.gen.VisualModifierCommand p
                    when p.modifier == orbit.protocol.gen.VisualModifierCommand.VISUALMODIFIER_INVINCIBILITY ->
                    invincible(ships.get(p.userId), p.activated);
            case PetLevelUpdateCommand p -> pet = pet(pet.owned(), pet.alive(), pet.hasFuel(), pet.active(), pet.id(),
                    pet.name(), p.petLevel, pet.health(), pet.fuel(), pet.fuelMax(), pet.heat(), pet.heatMax(), pet.gear());
            case PetStatusCommand p -> petStatus(p);
            case PetActivationCommand p -> activatePet(p.petId, p.ownerId, p.petName, p.petFactionId, p.petClanID,
                    p.clanTag, p.clanRelationship != null ? p.clanRelationship.type : 0, p.x, p.y, nanos);
            case PetDeactivationCommand p -> {
                removeShip(p.petId);
                if (hero.petId == p.petId) {
                    hero.petId = 0;
                }
                if (pet.id() == p.petId) {
                    pet = pet(pet.owned(), pet.alive(), pet.hasFuel(), false, pet.id(), pet.name(), pet.level(),
                            pet.health(), pet.fuel(), pet.fuelMax(), pet.heat(), pet.heatMax(), pet.gear());
                }
            }
            case AddBoxCommand p -> collectables.put(p.hash,
                    new Collectable(p.hash, CollectableKind.BOX, p.boxType, -1, p.x, p.y));
            case AddOreCommand p -> collectables.put(p.hash, new Collectable(p.hash, CollectableKind.ORE, "",
                    p.oreType != null ? p.oreType.typeValue : -1, p.x, p.y));
            case RemoveCollectableCommand p -> collectables.remove(p.hash);
            case orbit.protocol.gen.EternalBlacklightInfoCommand p -> {
                if (p.waveInfo != null) {
                    ebgWave(p.waveInfo, nanos);
                }
                if (p.cpuInfoCommand != null) {
                    ebgCpus(p.cpuInfoCommand.cpuCount, nanos);
                }
                if (p.boosterInfoCommand != null) {
                    ebgBoosters(p.boosterInfoCommand, nanos);
                }
            }
            case orbit.protocol.gen.PayloadEscortInfoCommand p -> {
                escort = escort.withSession(p.isInSession, p.totalScore, nanos);
                if (p.keyInfoCommand != null) {
                    escort = escort.withKeys(p.keyInfoCommand.keyCount, nanos);
                }
                if (p.timeInfoCommand != null) {
                    escortTimes(p.timeInfoCommand, nanos);
                }
            }
            case orbit.protocol.gen.PayloadEscortKeyInfoCommand p -> escort = escort.withKeys(p.keyCount, nanos);
            case orbit.protocol.gen.DispatchGetRetrieverListCommand p -> dispatchList(p, nanos);
            case orbit.protocol.gen.DispatchSlotInfoCommand p -> {
                WorldSnapshot.Dispatch d = dispatch;
                dispatch = new WorldSnapshot.Dispatch(d.available(), d.inProgress(), d.availableNanos(), d.inProgressNanos(),
                        p.availableSlotCount, p.currentMaxSlotCount, nanos, d.message(), d.messageNanos());
            }
            case orbit.protocol.gen.DispatchMessageCommand p -> {
                WorldSnapshot.Dispatch d = dispatch;
                dispatch = new WorldSnapshot.Dispatch(d.available(), d.inProgress(), d.availableNanos(), d.inProgressNanos(),
                        d.freeSlots(), d.maxSlots(), d.slotsNanos(), p.messageType, nanos);
            }
            case orbit.protocol.gen.PayloadEscortTimeInfoCommand p -> escortTimes(p, nanos);
            case orbit.protocol.gen.PayloadEscortScoreCommand p -> escort = escort.withScore(p.totalScore, p.runScore, nanos);
            case orbit.protocol.gen.EternalBlacklightWaveInfoCommand p -> ebgWave(p, nanos);
            case orbit.protocol.gen.ChrominUpdateCommand p -> {
                if (chromin.nanos() == 0 || chromin.max() != p.maxAmt) {
                    log.info("Chromin: {} of {}", (long) p.currentAmt, (long) p.maxAmt);
                }
                chromin = new WorldSnapshot.Chromin(p.currentAmt, p.maxAmt, nanos);
            }
            case orbit.protocol.gen.EternalBlacklightCpuInfoCommand p -> ebgCpus(p.cpuCount, nanos);
            case orbit.protocol.gen.EternalBlacklightBoosterInfoCommand p -> ebgBoosters(p, nanos);
            case orbit.protocol.gen.EternalBlacklightSkillPointInfoCommand p -> {
                WorldSnapshot.Eternal e = eternal;
                eternal = new WorldSnapshot.Eternal(e.cpus(), e.wave(), e.furthest(), p.skillPoint, e.options(), e.taken(),
                        nanos);
            }
            case JumpgateCreateCommand p -> portals.put(p.gateId,
                    new Portal(p.gateId, p.x, p.y, p.factionId, p.designId, p.isVisibleOnMinimap));
            // a galaxy gate's portal goes when it is used up or the gate ends (the client's JumpGateRemoveCommand)
            case orbit.protocol.gen.JumpGateRemoveCommand p -> portals.remove(p.gateId);
            case orbit.protocol.gen.GalaxyGateBuilderInfoCommand p -> gateInfo(p, nanos);
            case orbit.protocol.gen.GalaxyGateBuilderGetGatePartsCommand p -> {
                if (p.errorCode == 0) {
                    gates.put((int) p.gateId, gate(p.gateId).withParts(p.gatePartIds.size()));
                }
            }
            case orbit.protocol.gen.GalaxyGateBuilderMultiEnergyCommand p -> {
                gateSpinError = p.errorCode;
                gateSpinNanos = nanos;
                if (p.errorCode == 0) {
                    gateMoney = p.money;
                    gateSamples = p.samples;
                    gateSpinSelected = p.spinamount_selected;
                    // the answer names the gate by its mode ("alpha"), its parts are the gate's collected ones (a live run:
                    // [2, 6, 5, 20, 13] — α's five)
                    for (WorldSnapshot.Gate g : List.copyOf(gates.values())) {
                        if (!g.mode().isEmpty() && g.mode().equalsIgnoreCase(p.gateMode)) {
                            gates.put(g.id(), g.withParts(p.gatePartIds.size()));
                        }
                    }
                }
            }
            case orbit.protocol.gen.GalaxyGateBuilderSetupGateCommand p -> {
                gateSetup = p.id;
                gateSetupError = p.errorCode;
                gateSetupNanos = nanos;
                if (p.errorCode == 0) {
                    gates.put((int) p.id, gate(p.id).withLives(p.livesLeft, p.lifePrice).withParts(0));
                    log.info("Gates {}: jump prepared, lives {}", p.id, p.livesLeft);
                } else {
                    log.info("Gates {}: jump not prepared, error {}", p.id, p.errorCode);
                }
            }
            case orbit.protocol.gen.GalaxyGateBuilderBuyLifeCommand p -> {
                if (p.errorCode == 0) {
                    gates.put((int) p.gateId, gate(p.gateId).withLives(p.livesLeft, p.lifePrice));
                    gateMoney = p.money;
                }
            }
            case orbit.protocol.gen.GalaxyGateBuilderGateWaveUpdateCommand p -> {
                gates.put((int) p.gateId, gate(p.gateId).withWave(p.currWave));
                log.info("Gates {}: wave {}", p.gateId, p.currWave);
            }
            case orbit.protocol.gen.GalaxyGateBuilderGateLifeLostCommand p -> {
                WorldSnapshot.Gate g = gate(p.gateId);
                gates.put((int) p.gateId, g.withLives(p.livesLeft, g.lifePrice()));
                log.info("Gates {}: life lost, left {}", p.gateId, p.livesLeft);
            }
            case orbit.protocol.gen.TrinityTrialsGateWindowCommand p -> {
                trinity = new WorldSnapshot.Trinity(p.attributeType, p.openAttributes.stream()
                        .map(t -> new String[] {t.param0, t.param1}).toList(), p.openDifficulty, p.lootId,
                        p.curLootAmount, p.isFree, nanos, trinity.level());
                log.info("Trinity: window — attribute {}, difficulty up to {}, keys {}{}", p.attributeType, p.openDifficulty,
                        p.curLootAmount, p.isFree ? ", free" : "");
            }
            case orbit.protocol.gen.Birthday2025GateWindowCommand p -> {
                boolean plain = p.commandList.stream().anyMatch(r -> r.level == 3 || r.level == 5);
                Map<Integer, Integer> costs = new java.util.TreeMap<>();
                String lootId = "";
                for (orbit.protocol.gen.Birthday2025GateRewardCommand r : p.commandList) {
                    int l = WorldSnapshot.Fiesta.level(r.level, plain);
                    if (l >= 1 && l <= 5) {
                        costs.put(l, r.costAmount);
                    }
                    if (lootId.isEmpty() && r.costLootId != null) {
                        lootId = r.costLootId;
                    }
                }
                fiesta = new WorldSnapshot.Fiesta(p.curLootAmount, p.curLevel, Map.copyOf(costs), lootId, nanos,
                        fiesta.points(), fiesta.rewardLevel(), fiesta.claimed(), fiesta.pointsNanos());
                log.info("Fiesta: window — coupons {}, open levels mask {}, prices {}", p.curLootAmount, p.curLevel, costs);
                for (orbit.protocol.gen.Birthday2025GateRewardCommand r : p.commandList) {
                    int l = WorldSnapshot.Fiesta.level(r.level, plain);
                    String line = fiestaRewards(r.lootShowCommandList, r.lootProbabilityModuleList);
                    if (l >= 1 && l <= 5 && !line.equals(fiestaRewardsLogged.put(l, line))) {
                        log.info("Fiesta: level {} rewards — {}", l, line); // once while the server sends the same
                    }
                }
            }
            case orbit.protocol.gen.Birthday2025PointRewardCommand p -> {
                fiesta = fiesta.withPoints(p.curPoints, p.curRewardLevel,
                        p.claimedIndexes == null ? java.util.Set.of() : java.util.Set.copyOf(p.claimedIndexes), nanos);
                log.info("Fiesta: activity points {}, reward level {}, claimed {}", p.curPoints, p.curRewardLevel,
                        p.claimedIndexes);
                String shown = fiestaRewards(p.lootShowCommandList, List.of());
                if (!shown.isEmpty() && !shown.equals(fiestaRewardsLogged.put(0, shown))) {
                    log.info("Fiesta: activity rewards shown (points of this level {}) — {}", p.curLevelPoints, shown);
                }
            }
            case orbit.protocol.gen.TrinityTrialsDropLevelCommand p -> {
                WorldSnapshot.TrinityLevel l = new WorldSnapshot.TrinityLevel(p.currentLevel, p.nextLevel, p.max,
                        p.costLootId == null ? "" : p.costLootId, p.costLootAmount, p.lootAmount, p.building, p.buildSeconds,
                        p.totalBuildSeconds, p.skipConsume, nanos);
                trinity = trinity.withLevel(l);
                log.info("Trinity: OS module — level {}{}; {}: need {} {}, have {}", l.current(),
                        l.max() ? " (last)" : "",
                        l.building() ? "upgrading, left " + l.buildSeconds() / 60 + " min, boost" : "upgrade",
                        l.costLootAmount(), orbit.world.ItemNames.of(l.costLootId()), l.lootAmount());
            }
            case orbit.protocol.gen.TrinityTrialsDropLevelOptionalCommand p ->
                    log.info("Trinity: OS module — the server answered the upgrade: {}", p.success ? "accepted" : "refused");
            case orbit.protocol.gen.GalaxyGateBuilderGateCompleteCommand p -> {
                gates.put((int) p.gateId, gate(p.gateId).completed(p.currPart, nanos));
                log.info("Gates {} cleared (part {})", p.gateId, p.currPart);
            }
            case AssetCreateCommand p -> {
                int type = p.type != null ? p.type.typeValue : -1;
                assets.put(p.assetId, new Asset(p.assetId, type, p.userName, p.posX, p.posY, p.factionId, p.clanId,
                        p.clanTag, p.invisible, p.clanRelation != null ? p.clanRelation.type : 0));
                if (type == RELAY_STATION) {
                    relay(p.assetId, p.posX, p.posY, nanos);
                }
            }
            case AssetRemoveCommand p -> {
                Asset gone = assets.remove(p.uid);
                if (gone != null && gone.type() == RELAY_STATION) {
                    ships.remove(p.uid);
                }
            }
            case orbit.protocol.gen.PlayerQueueRegistrationCommand p -> {
                low = low.queued(p.gateId, p.positionInQueue, nanos);
                log.info("Gates queue {}: place {}", p.gateId, p.positionInQueue);
            }
            case orbit.protocol.gen.PlayerQueueAlreadyRegisteredCommand p -> low = low.queued(p.gateId,
                    low.queueGate() == p.gateId ? low.queuePosition() : 0, nanos);
            case MapAddPOICommand p -> zones.put(p.poiId, new Zone(p.poiId, p.poiType != null ? p.poiType.typeValue : -1,
                    p.shape, List.copyOf(p.shapeCoordinates), p.inverted, p.active));
            case MapRemovePOICommand p -> zones.remove(p.poiId);
            case AttributeHitpointUpdateCommand p -> hero.health = hero.health.withHp(p.hitpointsNow, p.hitpointsMax);
            case AttributeShieldUpdateCommand p -> hero.health = hero.health.withOwnShield(p.shieldNow, p.shieldMax);
            case HitpointInfoCommand p -> hero.health = hero.health.withHp(p.hitpoints, p.hitpointsMax)
                    .withNanoHull(p.nanoHull, p.nanoHullMax);
            case AttributeShipSpeedUpdateCommand p -> setHeroSpeed(p.newSpeed, nanos, "update");
            case AttributeCreditsUpdateCommand p -> balance(p.credits, p.uridium);
            case AttributeLevelUpUpdateCommand p -> hero.level = p.level;
            case ShipSelectionCommand p -> select(p);
            case ShipDeselectionCommand p -> hero.selectedId = 0;
            case AttackLaserRunCommand p -> {
                if (p.attackerId == hero.id) {
                    hero.attackTargetId = p.targetId;
                }
                ShipState s = ships.get(p.attackerId);
                if (s != null) {
                    s.attackTargetId = p.targetId;
                }
            }
            case AttackAbortLaserCommand p -> {
                if (p.uid == hero.id) {
                    hero.attackTargetId = 0;
                }
                ShipState s = ships.get(p.uid);
                if (s != null) {
                    s.attackTargetId = 0;
                }
            }
            case AttackHitCommand p -> {
                hit(p);
                if (p.victimId == hero.id && p.attackerId != 0) {
                    heroHitBy.put(p.attackerId, nanos);
                }
            }
            case GroupInitializationCommand p -> initGroup(p);
            case GroupMemberUpdateCommand p -> updateGroupMember(p);
            case GroupCloseCommand p -> group = Group.NONE;
            case orbit.protocol.gen.LeaderChangeCommand p -> group = new Group(group.id(), p.leaderId, group.members());
            case orbit.protocol.gen.InvitationInitializationCommand p -> {
                invitations.removeIf(i -> i.inviterId() == p.inviterId && i.candidateId() == p.candidateId);
                invitations.add(new WorldSnapshot.Invitation(p.inviterId, p.inviterName, p.candidateId, p.candidateName,
                        p.candidateId == hero.id));
            }
            case orbit.protocol.gen.InvitationRemovalCommand p -> invitations.removeIf(i -> i.candidateId() == p.candidateId);
            case orbit.protocol.gen.AttributeBoosterUpdateCommand p -> boosters(p, nanos);
            case orbit.protocol.gen.AddMineCommand p ->
                    mines.put(p.hash, new WorldSnapshot.Mine(p.hash, p.typeId, p.x, p.y));
            case orbit.protocol.gen.RemoveMineCommand p -> mines.remove(p.hash);
            case orbit.protocol.gen.LMMineExplodedCommand p -> mines.remove(p.hash);
            case orbit.protocol.gen.ContactListInitializationCommand p -> {
                contacts.clear();
                if (p.contactsCommand != null) {
                    p.contactsCommand.contacts.forEach(this::contact);
                }
            }
            case orbit.protocol.gen.ContactListUpdateContactsCommand p -> p.contacts.forEach(this::contact);
            case orbit.protocol.gen.ContactListEntryAttributeCommand p -> {
                // a contact's attributes on their own (online, the map it moved to): as an entry without types
                orbit.protocol.gen.ContactListEntryModule e = new orbit.protocol.gen.ContactListEntryModule();
                e.attributeCommand = p;
                contact(e);
            }
            case orbit.protocol.gen.ContactListRemoveContactsCommand p -> p.contactUserIds.forEach(contacts::remove);
            case MapAssetActionAvailableCommand p -> {
                if (p.activatable) {
                    activatable.putIfAbsent(p.mapAssetId, nanos);
                } else {
                    activatable.remove(p.mapAssetId);
                }
            }
            case JumpInitiatedCommand p -> jumpingTo = p.mapId;
            case KillScreenPostCommand p -> {
                if (boxCheck != null) {
                    // the client's map is gone with the ship, the check's boxes with it (live 2026-11-12 on ge3: a box
                    // check left up kept the bot off the kill screen)
                    log.warn("Ship destroyed during the box check — no more check");
                    boxCheck = null;
                }
                hero.alive = false;
                hero.selectedId = 0;
                hero.attackTargetId = 0;
                death = new WorldSnapshot.Death(p.killerName, p.cause != null ? p.cause.cause : -1, options(p.options));
            }
            case KillScreenUpdateCommand p -> {
                if (death != null) {
                    death = new WorldSnapshot.Death(death.killer(), death.cause(), options(p.options));
                }
            }
            case UserSettingsCommand p -> {
                if (p.windowSettingsModule != null && p.windowSettingsModule.minmapScale > 0) {
                    hero.minimapScale = p.windowSettingsModule.minmapScale;
                }
            }
            case MenuInitializationCommand p -> initItems(p, nanos);
            case MenuItemStatusCommand p -> updateItem(p);
            case MenuItemTimerCommand p -> updateTimer(p, nanos);
            case MenuItemCooldownGroupTimerCommand p -> updateGroupTimer(p, nanos);
            case AttackHitNoLockCommand p -> {
                hitNoLock(p);
                if (p.victimId == hero.id && p.attackerId != 0) {
                    heroHitBy.put(p.attackerId, nanos);
                }
            }
            case orbit.protocol.gen.TradeReplyCommand p -> {
                tradePrices.clear();
                for (orbit.protocol.gen.OrePriceModule o : p.priceInfos) {
                    if (o.oreType != null) {
                        tradePrices.put((int) o.oreType.typeValue, o.price);
                    }
                }
                tradeNanos = nanos;
            }
            // the trade window's prices, at the refinery (after TradeRequest) and with the pet's trade pod (after
            // its mode, no request) alike — ru1 2026-11-11; the pod pays 30 % more
            case orbit.protocol.gen.OreTradeInfoCommand p -> {
                tradePrices.clear();
                int[][] prices = {{0, p.prometiumPrice}, {1, p.enduriumPrice}, {2, p.terbiumPrice}, {4, p.prometidPrice},
                        {5, p.duraniumPrice}, {6, p.promeriumPrice}, {7, p.sepromPrice}, {28, p.osmiumPrice}};
                for (int[] o : prices) {
                    if (o[1] > 0) {
                        tradePrices.put(o[0], o[1]);
                    }
                }
                // palladium is exchanged, not bought: a rate above 0 (5-2's trader) is its price; −1 elsewhere
                if (p.palladiumExchangeRate > 0) {
                    tradePrices.put(8, p.palladiumExchangeRate);
                }
                tradeNanos = nanos;
                log.info("Trade open ({}): promethium {}, seprom {}{}",
                        p.type == 3 ? "pet trade module" : p.type == 5 ? "pirate station" : "refiner, type " + p.type,
                        p.prometiumPrice, p.sepromPrice,
                        p.palladiumExchangeRate > 0 ? ", palladium: exchange by " + p.palladiumExchangeRate : "");
            }
            case orbit.protocol.gen.PetTradeWindowShowCommand p -> petTradeNanos = nanos;
            case orbit.protocol.gen.CaptchaTriggerCommand p -> {
                boxCheck = new WorldSnapshot.BoxCheck(p.type, p.captchaParam, p.captchaTimer, p.posX, p.posY, p.Radius,
                        p.blackBox, p.redBox, nanos, layOutCheckBoxes(p.posX, p.posY, p.Radius, p.blackBox, p.redBox));
                log.warn("{} (black {}, red {}, circle at {}/{} with radius {})", boxCheck.text(nanos), p.blackBox, p.redBox,
                        p.posX / 100, p.posY / 100, p.Radius);
            }
            case orbit.protocol.gen.CPUInfoAutoRocketCommand p ->
                    log.info("Server: rocket auto-launch (AROL-X) {}", p.isActive ? "on" : "off");
            case orbit.protocol.gen.CPUInfoAutoRocketLauncherCommand p ->
                    log.info("Server: rocket launcher auto-reload (RLLB-X) {}", p.active ? "on" : "off");
            case orbit.protocol.gen.CaptchaResolvedCommand p -> {
                log.warn("Box check passed");
                boxCheck = null;
            }
            case orbit.protocol.gen.CaptchaExplodeCommand p -> {
                log.error("Box check failed — ship destroyed");
                boxCheck = null;
            }
            case orbit.protocol.gen.LabUpdateItemCommand p -> {
                Map<Integer, WorldSnapshot.Enrichment> items = new java.util.TreeMap<>(lab.items());
                for (orbit.protocol.gen.UpdateItemModule u : p.itemsUpdatedInfo) {
                    if (u.itemToUpdate != null && u.oreCountToUpdateWith != null && u.oreCountToUpdateWith.oreType != null) {
                        items.put((int) u.itemToUpdate.itemValue, new WorldSnapshot.Enrichment(
                                u.oreCountToUpdateWith.oreType.typeValue, Math.round(u.oreCountToUpdateWith.count)));
                    }
                }
                lab = new WorldSnapshot.Lab(Map.copyOf(items), nanos);
            }
            case orbit.protocol.gen.NameChangeCommand p -> {
                // the pilot renamed on the website: the game says so (the client's own command)
                if (p.userId == hero.id && hero.id != 0 && p.newName != null && !p.newName.isBlank()) {
                    hero.name = p.newName;
                } else if (ships.containsKey(p.userId) && p.newName != null) {
                    log.debug("Ship {} now {}", p.userId, p.newName);
                }
            }
            case AttributeOreCountUpdateCommand p -> {
                // the game logs no line for ore picked up (palladium…): the hold's growth is noted for the map's feed;
                // not the first list after a login or a ship change (another hold), not what selling or refining takes
                boolean same = !ores.isEmpty() && oresNanos >= loginNanos;
                Map<Integer, Double> before = Map.copyOf(ores);
                ores.clear();
                oresNanos = nanos;
                for (OreCountModule o : p.oreCountList) {
                    ores.put(o.oreType != null ? (int) o.oreType.typeValue : -1, o.count);
                }
                if (same) {
                    ores.forEach((type, count) -> {
                        double gained = count - before.getOrDefault(type, 0.0);
                        if (type >= 0 && gained >= 1) {
                            note(new GameNote(nanos, "ore_" + type, gained, null));
                        }
                    });
                }
            }
            case orbit.protocol.gen.AssemblyRecipeContentModule p -> {
                if (p.recipes != null) {
                    for (orbit.protocol.gen.AssemblyRecipeModule r : p.recipes) {
                        recipe(r.recipeLootId, r.status, nanos);
                    }
                }
            }
            case orbit.protocol.gen.AssemblyRecipeStatusUpdateCommand p -> recipe(p.lootId, p.status, nanos);
            case InventoryItemUpdatedCommand p -> {
                if (p.item != null) {
                    resources.put(p.item.lootId, p.item.amount);
                }
            }
            case LegacyModule p -> {
                recon("text", p.message.length() > 12 ? p.message.substring(0, p.message.indexOf('|', 4) > 0
                        ? Math.min(p.message.length(), p.message.indexOf('|', p.message.indexOf('|', 2) + 1) + 1) : 12)
                        : p.message, p.message);
                legacy(p.message, nanos);
            }
            default -> recon("packet", packet.getClass().getSimpleName(), fields(packet));
        }
    }

    /**
     * Temporary recon on the Blacklight maps (the bot cannot tell that a train killed the behemoth while it
     * was elsewhere — what does the server say about it?): the first few of each packet the model
     * does not take, and of each kind of text message, go to the log with their fields.
     */
    private final Map<String, Integer> reconSeen = new HashMap<>();

    private void recon(String what, String kind, String content) {
        if (hero.mapId < 306 || hero.mapId > 308) {
            return;
        }
        int n = reconSeen.merge(kind, 1, Integer::sum);
        if (n <= 5) {
            // no tokens in the log (a payment offer's link carried one, 2026-11-13)
            String safe = content.replaceAll("(?i)(req|sid|dosid|token|session|hash|key)([=:])[^ ,&}\\]\"]+", "$1$2***");
            log.info("BL scouting ({}): {} — {}", what, kind, safe.length() > 400 ? safe.substring(0, 400) + "…" : safe);
        }
    }

    private static String fields(Object p) {
        StringBuilder sb = new StringBuilder();
        for (java.lang.reflect.Field f : p.getClass().getFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            try {
                Object v = f.get(p);
                sb.append(f.getName()).append('=').append(v instanceof Object[] a ? java.util.Arrays.toString(a) : v).append(' ');
            } catch (IllegalAccessException e) {
                // skipped
            }
        }
        return sb.toString().strip();
    }

    /** Applies a packet the bot sent at {@code nanos}; only the hero's movement matters. */
    public synchronized void applyOutgoing(Packet packet, long nanos) {
        if (packet instanceof orbit.protocol.gen.LoginRequest) {
            newConnection = true;
        } else if (packet instanceof MoveRequest m) {
            // the client starts from where it shows the ship, which is what it reports as position
            hero.motion = Motion.fromAtSpeed(m.positionX, m.positionY, m.targetX, m.targetY, hero.speed, nanos);
        } else if (packet instanceof orbit.protocol.gen.PetGearActivationRequest r && r.gearTypeToActivate != null) {
            // the client shows the chosen mode at the click (PetWindowAssembly.setSelectedItem); the server sends
            // PetGearSelectCommand only when it sets one itself (at login: passive) — the card stayed passive
            pet = pet(pet.owned(), pet.alive(), pet.hasFuel(), pet.active(), pet.id(), pet.name(), pet.level(),
                    pet.health(), pet.fuel(), pet.fuelMax(), pet.heat(), pet.heatMax(), r.gearTypeToActivate.typeValue);
            pet = petWith(nanos, pet.gears(), pet.repairCost(), pet.comboRepair());
        } else if (packet instanceof orbit.protocol.gen.CaptchaCollectRequest r && boxCheck != null) {
            // the client takes a picked box off the map at once (BoxCaptchaTrait.removeBox)
            List<WorldSnapshot.BoxCheck.CheckBox> boxes = new ArrayList<>(boxCheck.boxes());
            boxes.replaceAll(b -> b.index() == r.index ? new WorldSnapshot.BoxCheck.CheckBox(b.index(), b.red(), b.x(), b.y(), true) : b);
            WorldSnapshot.BoxCheck c = boxCheck;
            boxCheck = new WorldSnapshot.BoxCheck(c.type(), c.amount(), c.seconds(), c.x(), c.y(), c.radius(), c.black(), c.red(),
                    c.sinceNanos(), List.copyOf(boxes));
        }
    }

    private final java.util.Random checkBoxRandom = new java.util.Random();

    /** Fiesta's reward lines last logged: level (0 = the activity rewards) → text; each logged once while unchanged. */
    private final Map<Integer, String> fiestaRewardsLogged = new java.util.HashMap<>();

    /** A Fiesta reward list as a log text: the sure items, then the chances ({@code 1–3 Pulse Core 20 %}). */
    static String fiestaRewards(List<orbit.protocol.gen.EventLootShowCommand> shown,
                                List<orbit.protocol.gen.LootProbabilityModule> chances) {
        StringBuilder sb = new StringBuilder();
        if (shown != null) {
            for (orbit.protocol.gen.EventLootShowCommand e : shown) {
                sb.append(sb.isEmpty() ? "" : ", ").append(String.format(java.util.Locale.ROOT, "%,d", e.lootAmount))
                        .append(' ').append(orbit.world.ItemNames.of(e.lootId));
            }
        }
        if (chances != null && !chances.isEmpty()) {
            sb.append(sb.isEmpty() ? "chances: " : "; chances: ");
            boolean first = true;
            for (orbit.protocol.gen.LootProbabilityModule c : chances) {
                String amount = c.minLootAmount == c.maxLootAmount
                        ? String.format(java.util.Locale.ROOT, "%,d", c.minLootAmount)
                        : String.format(java.util.Locale.ROOT, "%,d–%,d", c.minLootAmount, c.maxLootAmount);
                sb.append(first ? "" : ", ").append(amount).append(' ').append(orbit.world.ItemNames.of(c.lootId)).append(' ')
                        .append(new java.math.BigDecimal(c.probabilityPercentage).round(new java.math.MathContext(3))
                                .stripTrailingZeros().toPlainString()).append(" %");
                first = false;
            }
        }
        return sb.toString();
    }

    /**
     * The check's boxes as the client lays them out ({@code BoxCaptchaTrait.addBoxes}, client 2026-11-04): on one
     * ring of 0.6–0.93 of the radius round the centre, evenly spaced from a random angle, colours in random order;
     * black boxes get indexes 0, 1, 2… in the order laid, red ones total−1, total−2…
     */
    static List<WorldSnapshot.BoxCheck.CheckBox> layOutCheckBoxes(int cx, int cy, int radius, int black, int red,
                                                                  java.util.Random random) {
        int total = Math.max(0, black) + Math.max(0, red);
        List<WorldSnapshot.BoxCheck.CheckBox> boxes = new ArrayList<>(total);
        double angle = random.nextDouble() * 2 * Math.PI;
        double step = total == 0 ? 0 : 2 * Math.PI / total;
        double ring = (random.nextDouble() / 3 + 0.6) * radius;
        int blackLeft = Math.max(0, black);
        int redLeft = Math.max(0, red);
        int blackLaid = 0;
        int redLaid = 0;
        for (int i = 0; i < total; i++) {
            int pick = (int) Math.floor(random.nextDouble() * (blackLeft + redLeft));
            int x = (int) (cx + Math.sin(angle) * ring);
            int y = (int) (cy + Math.cos(angle) * ring);
            if (pick < blackLeft) {
                blackLeft--;
                boxes.add(new WorldSnapshot.BoxCheck.CheckBox(blackLaid++, false, x, y, false));
            } else {
                redLeft--;
                redLaid++;
                boxes.add(new WorldSnapshot.BoxCheck.CheckBox(total - redLaid, true, x, y, false));
            }
            angle += step;
        }
        return List.copyOf(boxes);
    }

    private List<WorldSnapshot.BoxCheck.CheckBox> layOutCheckBoxes(int cx, int cy, int radius, int black, int red) {
        return layOutCheckBoxes(cx, cy, radius, black, red, checkBoxRandom);
    }

    /**
     * The server has sent all zones (walls) of the map: {@code POIReadyCommand} after the {@code MapAddPOICommand}s, 1–3 s
     * after the map is entered (the client assembles its zones on it); false again on every map load.
     */
    public synchronized boolean zonesReady() {
        return zonesReady;
    }

    public synchronized WorldSnapshot snapshot(long nanos) {
        Motion m = hero.motion;
        WorldSnapshot.Hero h = new WorldSnapshot.Hero(hero.id, hero.name, hero.shipType, hero.mapId,
                (int) Math.round(m.x(nanos)), (int) Math.round(m.y(nanos)), m.moving(nanos),
                (int) Math.round(m.toX()), (int) Math.round(m.toY()), hero.speed, hero.health, hero.factionId,
                hero.clanId, hero.level, hero.credits, hero.uridium, hero.experience, hero.honor, hero.cargoFree, hero.cargoMax, hero.premium,
                hero.cloaked, hero.alive, hero.selectedId, hero.attackTargetId, attackers(nanos), hero.petId, hero.config,
                hero.enemyWarning, hero.minimapScale, hero.beacon, hero.formation, hero.formationNanos);
        Map<Integer, WorldSnapshot.Ship> shipViews = new LinkedHashMap<>();
        for (ShipState s : ships.values()) {
            shipViews.put(s.id, new WorldSnapshot.Ship(s.id, s.kind, s.name, s.typeId, s.factionId, s.clanId,
                    s.clanTag, s.relation, s.cloaked, (int) Math.round(s.motion.x(nanos)),
                    (int) Math.round(s.motion.y(nanos)), s.motion.moving(nanos), (int) Math.round(s.motion.toX()),
                    (int) Math.round(s.motion.toY()), s.health, s.attackTargetId, s.ownerId, s.lockedByOther,
                    s.invincibleUntil > nanos));
        }
        return new WorldSnapshot(nanos, h, Map.copyOf(shipViews), Map.copyOf(collectables), Map.copyOf(portals),
                Map.copyOf(assets), Map.copyOf(zones), group, Map.copyOf(items),
                new WorldSnapshot.Inventory(Map.copyOf(ores), Map.copyOf(resources), Map.copyOf(bootyKeys),
                        Map.copyOf(tradePrices), tradeNanos, petTradeNanos, Map.copyOf(recipes), lab, oresNanos,
                        loginNanos), pet.withHpLink(hpLink && pet.active(), hpLinkReadyNanos),
                Map.copyOf(activatable), jumpingTo, death, java.util.Set.copyOf(slotItems), recentKills(nanos),
                new WorldSnapshot.Rewards(gainedCredits, gainedUridium, gainedHonor, gainedExperience, Map.copyOf(loot),
                        spentCredits, spentUridium),
                List.copyOf(invitations), List.copyOf(contacts.values()), Map.copyOf(mines),
                boostersKnown ? new WorldSnapshot.Boosters(true, activeBoosters(), Map.copyOf(boosterTotals))
                        : WorldSnapshot.Boosters.NONE,
                new WorldSnapshot.JumpCpu(jumpCpuEquipped, jumpVouchers, Map.copyOf(jumpPrices), jumpPricesNanos,
                        jumpConfirmedMap, jumpConfirmedPrice, jumpConfirmedNanos, jumpCountdownMap, jumpCountdownSeconds,
                        jumpCountdownNanos, jumpBlockedNanos), boxCheck, quests.snapshot(),
                new WorldSnapshot.Damage(Map.copyOf(dealt), Map.copyOf(received), Map.copyOf(taken)),
                new WorldSnapshot.Gates(Map.copyOf(gates), gateMoney, gateSamples, gateEnergyCost, gateSpinAmounts,
                        gateSpinSelected, gateInfoNanos, gateSetup, gateSetupError, gateSetupNanos, gateSpinError,
                        gateSpinNanos, trinity, eternal, low, escort, dispatch, chromin, fiesta), Map.copyOf(slotBars));
    }

    private WorldSnapshot.Escort escort = WorldSnapshot.Escort.NONE;
    private WorldSnapshot.Dispatch dispatch = WorldSnapshot.Dispatch.NONE;

    private void dispatchList(orbit.protocol.gen.DispatchGetRetrieverListCommand p, long nanos) {
        List<WorldSnapshot.Retriever> list = new ArrayList<>();
        for (orbit.protocol.gen.DispatchModule m : p.retrieverList) {
            list.add(new WorldSnapshot.Retriever(m.id, m.slotId, m.duration));
        }
        WorldSnapshot.Dispatch d = dispatch;
        dispatch = p.statusType == orbit.protocol.gen.DispatchGetRetrieverListCommand.STATUSTYPE_IN_PROGRESS
                ? new WorldSnapshot.Dispatch(d.available(), List.copyOf(list), d.availableNanos(), nanos, d.freeSlots(),
                        d.maxSlots(), d.slotsNanos(), d.message(), d.messageNanos())
                : new WorldSnapshot.Dispatch(List.copyOf(list), d.inProgress(), nanos, d.inProgressNanos(), d.freeSlots(),
                        d.maxSlots(), d.slotsNanos(), d.message(), d.messageNanos());
    }
    /** The HP Link working ({@code VisualModifierCommand} 86), its gear's cooldown end ({@code PetBuffCommand} 9). */
    private boolean hpLink;
    private long hpLinkReadyNanos;

    private void escortTimes(orbit.protocol.gen.PayloadEscortTimeInfoCommand p, long nanos) {
        escort = escort.withTimes(p.timeToNextSpawn, p.timeToGateClose, p.timeToSessionEnd, nanos);
    }

    private WorldSnapshot.Eternal eternal = WorldSnapshot.Eternal.NONE;

    private static List<int[]> boosters(List<orbit.protocol.gen.EternalBlacklightBoosterCommand> list) {
        List<int[]> out = new ArrayList<>();
        for (orbit.protocol.gen.EternalBlacklightBoosterCommand b : list) {
            if (b != null) {
                out.add(new int[] {b.boosterType, b.value});
            }
        }
        return List.copyOf(out);
    }

    private void ebgWave(orbit.protocol.gen.EternalBlacklightWaveInfoCommand p, long nanos) {
        WorldSnapshot.Eternal e = eternal;
        eternal = new WorldSnapshot.Eternal(e.cpus(), p.currentWave, p.furthestWave, e.points(), e.options(), e.taken(), nanos);
    }

    private void ebgCpus(int cpus, long nanos) {
        WorldSnapshot.Eternal e = eternal;
        eternal = new WorldSnapshot.Eternal(cpus, e.wave(), e.furthest(), e.points(), e.options(), e.taken(), nanos);
    }

    private void ebgBoosters(orbit.protocol.gen.EternalBlacklightBoosterInfoCommand p, long nanos) {
        WorldSnapshot.Eternal e = eternal;
        List<orbit.protocol.gen.EternalBlacklightBoosterCommand> offered = new ArrayList<>();
        offered.add(p.option1);
        offered.add(p.option2);
        offered.add(p.option3);
        int points = p.skillPointInfo != null ? p.skillPointInfo.skillPoint : e.points();
        eternal = new WorldSnapshot.Eternal(e.cpus(), e.wave(), e.furthest(), points, boosters(offered),
                boosters(p.currentBooster), nanos);
    }

    /** The assembly's recipes by their loot id (kept over map changes: the assembly is the account's). */
    private final Map<String, WorldSnapshot.Recipe> recipes = new HashMap<>();
    /** The galaxy gates by the builder's number (kept over map changes: the account's). */
    private final Map<Integer, WorldSnapshot.Gate> gates = new HashMap<>();
    private WorldSnapshot.Chromin chromin = WorldSnapshot.Chromin.NONE;
    private WorldSnapshot.Fiesta fiesta = WorldSnapshot.Fiesta.NONE;
    private double gateMoney = -1;
    private double gateSamples = -1;
    private int gateEnergyCost;
    private List<Integer> gateSpinAmounts = List.of();
    private int gateSpinSelected;
    private long gateInfoNanos;
    private int gateSetup;
    private int gateSetupError;
    private long gateSetupNanos;
    private int gateSpinError;
    private long gateSpinNanos;
    private WorldSnapshot.Trinity trinity = WorldSnapshot.Trinity.NONE;

    private WorldSnapshot.Gate gate(int id) {
        return gates.getOrDefault(id, WorldSnapshot.Gate.of(id));
    }

    private void gateInfo(orbit.protocol.gen.GalaxyGateBuilderInfoCommand p, long nanos) {
        gateMoney = p.money;
        gateSamples = p.samples;
        gateEnergyCost = p.energy_cost;
        gateSpinAmounts = p.spinAmounts.stream().map(b -> (int) b).toList();
        gateSpinSelected = p.spinamount_selected;
        gateInfoNanos = nanos;
        for (orbit.protocol.gen.GalaxyGateBuilderGateModule g : p.gates) {
            WorldSnapshot.Gate old = gates.get((int) g.id);
            gates.put((int) g.id, new WorldSnapshot.Gate(g.id, g.state, g.mode, g.currPart, g.currWave, g.livesLeft,
                    g.lifePrice, g.multiplier, old != null ? old.completedNanos() : 0));
        }
    }

    private void recipe(String id, orbit.protocol.gen.AssemblyRecipeStatusModule st, long nanos) {
        if (id == null || id.isBlank() || st == null) {
            return;
        }
        WorldSnapshot.Recipe r = switch (st) {
            case orbit.protocol.gen.AssemblyRecipeAvailableStatusModule a ->
                    new WorldSnapshot.Recipe(id, WorldSnapshot.RecipeState.AVAILABLE, 0, 0, -1);
            case orbit.protocol.gen.AssemblyRecipeUnavailableStatusModule u ->
                    new WorldSnapshot.Recipe(id, WorldSnapshot.RecipeState.UNAVAILABLE, 0, 0, u.type);
            case orbit.protocol.gen.AssemblyRecipeBuildStatusModule b ->
                    new WorldSnapshot.Recipe(id, WorldSnapshot.RecipeState.BUILDING, b.buildAmount,
                            nanos + (long) (b.remainingTimeMillis * 1_000_000L), -1);
            case orbit.protocol.gen.AssemblyRecipeReadyToCollectStatusModule c ->
                    new WorldSnapshot.Recipe(id, WorldSnapshot.RecipeState.READY, c.buildAmount, 0, -1);
            default -> new WorldSnapshot.Recipe(id, WorldSnapshot.RecipeState.OTHER, 0, 0, -1);
        };
        recipes.put(id, r);
    }

    /** {@link WorldSnapshot.Damage}: since the map was entered. */
    private final Map<Integer, Long> dealt = new HashMap<>();
    private final Map<Integer, Long> received = new HashMap<>();
    private final Map<Integer, Long> taken = new HashMap<>();

    private WorldSnapshot.BoxCheck boxCheck;
    private final QuestBook quests = new QuestBook();

    private boolean jumpCpuEquipped;
    private int jumpVouchers = -1;
    private final Map<Integer, Integer> jumpPrices = new HashMap<>();
    private long jumpPricesNanos;
    private int jumpConfirmedMap;
    private int jumpConfirmedPrice;
    private long jumpConfirmedNanos;
    private int jumpCountdownMap;
    private int jumpCountdownSeconds;
    private long jumpCountdownNanos;
    /** When the server last refused an item as still cooling down ({@code 0|A|STM|ttip_block_cooldown}). */
    private long jumpBlockedNanos;

    /** {@code 0|A|JCPU|…}: the price table, a confirmed map, the countdown. */
    private void jumpCpu(String[] a, long nanos) {
        switch (a[3]) {
            case "I" -> {
                jumpPrices.clear();
                for (int i = 4; i + 1 < a.length; i += 2) {
                    int price = parseInt(a[i], -1);
                    for (String m : a[i + 1].split(";")) {
                        if (!m.isBlank()) {
                            jumpPrices.put(parseInt(m, 0), price);
                        }
                    }
                }
                jumpPricesNanos = nanos;
            }
            case "C" -> {
                if (a.length >= 6) {
                    jumpConfirmedMap = parseInt(a[4], 0);
                    jumpConfirmedPrice = parseInt(a[5], -1);
                    jumpConfirmedNanos = nanos;
                }
            }
            case "S" -> {
                if (a.length >= 6) {
                    jumpCountdownSeconds = parseInt(a[4], 0);
                    jumpCountdownMap = parseInt(a[5], 0);
                    jumpCountdownNanos = nanos;
                }
            }
            default -> {
                // other jump CPU messages: not part of the model
            }
        }
        if (!"I".equals(a[3])) {
            log.info("CPU jump, server: {}", String.join("|", a)); // rare and still being learnt
        }
    }

    private double gainedCredits;
    /** What the balance fell by, all told: the spending (each purchase, repair, gate life, quick transport…). */
    private double spentCredits;
    private double spentUridium;
    private boolean balanceKnown;

    /** The hero's balance as the server tells it; a fall is counted as spent. */
    private void balance(double credits, double uridium) {
        if (balanceKnown) {
            spentCredits += Math.max(0, hero.credits - credits);
            spentUridium += Math.max(0, hero.uridium - uridium);
            if (hero.uridium - uridium >= 1) {
                // each fall told: the spent amount in the hourly summary came with no purchase in the log (live
                // 2026-11-17, 1 709 uridium) — what fell when, to be matched with what the bot did then
                log.info("Uridium: −{} (was {}, now {})", Num.group(hero.uridium - uridium),
                        Num.group(hero.uridium), Num.group(uridium));
            }
        }
        balanceKnown = true;
        hero.credits = credits;
        hero.uridium = uridium;
    }
    private double gainedUridium;
    private double gainedHonor;
    private double gainedExperience;
    private final Map<String, Double> loot = new java.util.TreeMap<>();

    /** Destroyed ships are remembered this long. */
    static final long KILL_MEMORY_NANOS = 30_000_000_000L;
    private final Map<Integer, WorldSnapshot.Kill> kills = new java.util.HashMap<>();

    private Map<Integer, WorldSnapshot.Kill> recentKills(long nanos) {
        kills.values().removeIf(k -> nanos - k.nanos() > KILL_MEMORY_NANOS);
        return Map.copyOf(kills);
    }

    /** Ships shooting lasers at the hero now, or that hit it within {@link #ATTACKER_MEMORY_NANOS}. */
    private List<Integer> attackers(long nanos) {
        if (hero.id == 0) {
            return List.of();
        }
        java.util.Set<Integer> ids = new java.util.LinkedHashSet<>();
        for (ShipState s : ships.values()) {
            if (s.attackTargetId == hero.id) {
                ids.add(s.id);
            }
        }
        heroHitBy.forEach((id, at) -> {
            if (nanos - at <= ATTACKER_MEMORY_NANOS) {
                ids.add(id);
            }
        });
        return List.copyOf(ids);
    }

    // ---- hero ----

    private static List<WorldSnapshot.RepairOption> options(List<KillScreenOptionModule> list) {
        List<WorldSnapshot.RepairOption> out = new ArrayList<>();
        for (KillScreenOptionModule o : list) {
            out.add(new WorldSnapshot.RepairOption(o.repairType != null ? o.repairType.repairTypeValue : -1,
                    o.price != null ? o.price.type : -1, o.price != null ? o.price.amount : -1, o.affordableForPlayer,
                    o.cooldownTime, o.buttonKey != null ? o.buttonKey.baseKey : ""));
        }
        return List.copyOf(out);
    }

    private void initHero(ShipInitializationCommand p, long nanos) {
        boolean revived = death != null || !hero.alive;
        death = null;
        pet = petLocator(0, 0, 0); // the locator's point was on the old map
        pet = petTargets(List.of(), 0); // and its targets
        // a login on a new connection (a map change, a reconnect) and a revive start with the pet in: the real client
        // launches it again and the server answers PetHeroActivationCommand (the recordings). Kept «out» when the line
        // dropped and no PetDeactivationCommand came, the bot never launched it again (live 2026-11-17: dead
        // during a reconnect at 01:45, the pet shown working and its locator silent for 9 hours). A jump on the same
        // connection (a gate's next part) leaves it out: taken for in there, the launch got no answer and the kamikaze
        // waited for it for half an hour (live 2026-11-21, α)
        if (newConnection || revived) {
            pet = pet(pet.owned(), pet.alive(), pet.hasFuel(), false, pet.id(), pet.name(), pet.level(), pet.health(),
                    pet.fuel(), pet.fuelMax(), pet.heat(), pet.heatMax(), pet.gear());
        }
        newConnection = false;
        // sent on every login (and on respawn); the server then lists the map contents again
        clearMap();
        hero.id = p.userId;
        hero.name = p.userName;
        hero.shipType = p.typeId;
        hero.mapId = p.mapId;
        hero.motion = Motion.at(p.x, p.y, nanos);
        hero.speed = p.speed;
        log.info("Ship speed at login: {} ({})", p.speed, p.typeId);
        hero.health = new Health(p.hitPoints, p.hitMax, p.shield, p.shieldMax, p.nanoHull, p.maxNanoHull);
        hero.factionId = p.factionId;
        hero.clanId = p.clanId;
        hero.level = p.level;
        balance(p.credits, p.uridium);
        hero.experience = p.ep;
        hero.honor = p.honourPoints;
        // cargoSpace is the free space: it grows by exactly the amount of ore sold (recordings)
        hero.cargoFree = p.cargoSpace;
        hero.cargoMax = p.cargoSpaceMax;
        loginNanos = nanos; // the hold's ores listed before are maybe another ship's (WorldSnapshot.cargoFree)
        hero.premium = p.premium;
        hero.cloaked = p.cloaked;
        hero.alive = true;
        hero.selectedId = 0;
    }

    /**
     * The client drives its own ship and ignores small differences to the beacon: beacons arrive
     * with uneven delay, and resetting to them doubles the error (measured on the recordings:
     * median 7 vs 12 units, p99 157 vs 368 against the positions the client reports in its
     * {@code MoveRequest}s). Only a jump far away (portal, teleport, stale state after a map
     * change) is taken over.
     */
    private void beacon(BeaconCommand p, long nanos) {
        hero.beacon = new Beacon(p.inRadiationZone, p.inStation, p.inPeaceArea, p.nearJumpGate, p.repairRobotActive);
        Motion m = hero.motion;
        double dx = m.x(nanos) - p.positionX;
        double dy = m.y(nanos) - p.positionY;
        double ax = m.x(nanos) - p.positionAheadX;
        double ay = m.y(nanos) - p.positionAheadY;
        if (Math.min(Math.hypot(dx, dy), Math.hypot(ax, ay)) > Math.max(BEACON_JUMP, 2.0 * hero.speed)) {
            // the server has the ship elsewhere: a lag, a jump, a move it did not take — it is right
            log.info("Server corrected the ship position: was {}/{}, now {}/{}", (int) m.x(nanos) / 100,
                    (int) m.y(nanos) / 100, p.positionX / 100, p.positionY / 100);
            hero.motion = Motion.at(p.positionX, p.positionY, nanos);
        }
        // diagnostics (2026-12-04, a live run on 3-BL: the ship went through the long wall twice, the walls known): where the
        // server and our reckoning have the ship once it is in a wall, one line an entry
        boolean in = inWall(p.positionX, p.positionY) || inWall(hero.motion.x(nanos), hero.motion.y(nanos));
        if (in && !beaconWallTold) {
            Motion n = hero.motion;
            log.warn("Ship in a wall (by server): server {}/{}, ahead {}/{}; estimated {}/{}, flying to {}/{}, speed {}",
                    p.positionX / 100, p.positionY / 100, p.positionAheadX / 100, p.positionAheadY / 100,
                    (int) n.x(nanos) / 100, (int) n.y(nanos) / 100, (int) n.toX() / 100, (int) n.toY() / 100, hero.speed);
        }
        beaconWallTold = in;
    }

    private boolean beaconWallTold;

    /** The point lies in a no-access zone (a wall) the server sent for this map. */
    private boolean inWall(double x, double y) {
        for (Zone z : zones.values()) {
            if (z.active() && (z.type() == orbit.protocol.gen.POITypeModule.POITYPE_NO_ACCESS
                    || z.type() == orbit.protocol.gen.POITypeModule.POITYPE_FACTION_NO_ACCESS)
                    && orbit.world.maps.ZoneGeometry.contains(z, x, y)) {
                return true;
            }
        }
        return false;
    }

    /** @param source which packet set it, for the log (where a speed came from: live 2026-11-11, 458 on every ship) */
    private void setHeroSpeed(int speed, long nanos, String source) {
        if (speed != hero.speed) {
            log.info("Ship speed: {} → {} ({}, on {}/{})", hero.speed, speed, source,
                    (int) hero.motion.x(nanos) / 100, (int) hero.motion.y(nanos) / 100);
        }
        hero.speed = speed;
        Motion m = hero.motion;
        if (m.moving(nanos)) {
            hero.motion = m.moveAtSpeed(nanos, m.toX(), m.toY(), speed);
        }
    }

    private void select(ShipSelectionCommand p) {
        hero.selectedId = p.userId;
        ShipState s = ships.get(p.userId);
        if (s != null) {
            s.health = new Health(p.hitpoints, p.hitpointsMax, p.shield, p.shieldMax, p.nanoHull, p.maxNanoHull);
        }
    }

    // ---- other ships ----

    private void createShip(ShipCreateCommand p, long nanos) {
        ShipState s = new ShipState(p.userId, p.npc ? ShipKind.NPC : ShipKind.PLAYER, Motion.at(p.x, p.y, nanos));
        s.name = p.userName;
        s.typeId = p.typeId;
        s.factionId = p.factionId;
        s.clanId = p.clanId;
        s.clanTag = p.clanTag;
        s.relation = p.clanDiplomacy != null ? p.clanDiplomacy.type : 0;
        s.cloaked = p.cloaked;
        ships.put(s.id, s);
        // a ship already shielded when it comes into view carries the modifier with it
        for (orbit.protocol.gen.VisualModifierCommand m : p.modifier) {
            if (m.modifier == orbit.protocol.gen.VisualModifierCommand.VISUALMODIFIER_INVINCIBILITY) {
                invincible(s, m.activated);
            }
        }
    }

    private void invincible(ShipState s, boolean on) {
        if (s == null) {
            return;
        }
        boolean was = s.invincibleUntil == Long.MAX_VALUE;
        s.invincibleUntil = on ? Long.MAX_VALUE : Long.MIN_VALUE;
        if (was != on && s.kind == ShipKind.NPC) {
            log.info("Invulnerability shield on {}: {}", s.name, on ? "on — attacking others while they exist" : "removed");
        }
    }

    /** {@code AssetTypeModule.ASSETTYPE_RELAY_STATION}: the LoW gate's relay stations (docs/LOW.md). */
    public static final int RELAY_STATION = 31;
    /** The relay stations' name as a target (no NPC name comes with the asset; the config's rule is looked up by it). */
    public static final String RELAY_NAME = "-=[ Relay ]=-";

    /**
     * A LoW relay station is selected and shot like a ship (the client's {@code TryToSelectMapAssetCommand} sends a
     * {@code ShipSelectRequest} with the asset's id), so it stands among the ships as an NPC that does not move; its
     * health is not told.
     */
    private void relay(int id, int x, int y, long nanos) {
        ShipState s = ships.get(id);
        if (s == null) {
            s = new ShipState(id, ShipKind.NPC, Motion.at(x, y, nanos));
            ships.put(id, s);
        }
        s.name = RELAY_NAME;
        s.typeId = "relay";
    }

    private WorldSnapshot.Low low = WorldSnapshot.Low.NONE;

    /** The LoW gate's plain texts (the client's {@code groupgate_*} strings of 2026; docs/LOW.md). */
    private void lowText(String text, long nanos) {
        if (text.contains("LoW Gate has been brought online")) {
            low = low.online(nanos);
        } else if (text.contains("Relay station activated")) {
            low = low.relay(nanos);
        } else if (text.contains("completed the LoW Gate")) {
            low = low.completed(nanos);
        } else if (text.contains("Century Falcon sighted")) {
            low = low.boss(nanos);
        } else if (text.contains("Century Falcon called reinforcements")) {
            low = low.swarm(nanos);
        } else if (text.contains("Mission failed")) {
            low = low.failed(nanos);
        } else if (text.contains("instance canceled") || text.contains("required group size in time")) {
            low = low.cancelled(nanos);
        }
    }

    private void activatePet(int petId, int ownerId, String name, int factionId, int clanId, String clanTag,
                             int relation, int x, int y, long nanos) {
        ShipState s = new ShipState(petId, ShipKind.PET, Motion.at(x, y, nanos));
        s.ownerId = ownerId;
        s.name = name;
        s.factionId = factionId;
        s.clanId = clanId;
        s.clanTag = clanTag;
        s.relation = relation;
        ships.put(petId, s);
        if (ownerId == hero.id) {
            hero.petId = petId;
        }
    }

    private void moveShip(MoveCommand p, long nanos) {
        ShipState s = ships.get(p.userId);
        if (s != null) {
            s.motion = s.motion.moveTo(nanos, p.x, p.y, p.timeToTarget);
        } else if (p.userId == hero.id) {
            hero.motion = hero.motion.moveTo(nanos, p.x, p.y, p.timeToTarget);
        }
    }

    private void removeShip(int id) {
        ships.remove(id);
        if (hero.selectedId == id) {
            hero.selectedId = 0;
        }
        for (ShipState s : ships.values()) {
            if (s.attackTargetId == id) {
                s.attackTargetId = 0;
            }
        }
        if (hero.attackTargetId == id) {
            hero.attackTargetId = 0;
        }
        heroHitBy.remove(id);
    }

    private void destroyed(int id, long nanos) {
        ShipState dead = ships.get(id);
        if (dead != null) {
            kills.put(id, new WorldSnapshot.Kill(id, dead.name, (int) Math.round(dead.motion.x(nanos)),
                    (int) Math.round(dead.motion.y(nanos)), nanos));
        }
        if (id == hero.id) {
            hero.alive = false;
            hero.selectedId = 0;
            hero.attackTargetId = 0;
            heroHitBy.clear();
            return;
        }
        removeShip(id);
    }

    private void hit(AttackHitCommand p) {
        if (p.damage > 0) {
            if (p.victimId == hero.id) {
                taken.merge(p.attackerId, (long) p.damage, Long::sum);
            } else {
                received.merge(p.victimId, (long) p.damage, Long::sum);
                if (p.attackerId == hero.id) {
                    dealt.merge(p.victimId, (long) p.damage, Long::sum);
                }
            }
        }
        if (p.victimId == hero.id) {
            hero.health = hero.health.withHp(p.victimHitpoints, -1).withShield(p.victimShield, -1)
                    .withNanoHull(p.victimNanoHull, -1);
            return;
        }
        ShipState s = ships.get(p.victimId);
        if (s != null) {
            s.health = s.health.withHp(p.victimHitpoints, -1).withShield(p.victimShield, -1)
                    .withNanoHull(p.victimNanoHull, -1);
        }
    }

    // ---- item bar ----

    private void initItems(MenuInitializationCommand p, long nanos) {
        if (!p.slotBars.isEmpty()) {
            slotItems.clear();
            slotBars.clear();
            for (SlotBarInitializationCommand bar : p.slotBars) {
                Map<Integer, String> slots = new java.util.TreeMap<>();
                for (SlotInfoCommand slot : bar.slots) {
                    slots.put(slot.slotId, slot.menuItemId == null ? "" : slot.menuItemId);
                    if (!slot.menuItemId.isBlank()) {
                        slotItems.add(slot.menuItemId);
                    }
                }
                slotBars.put(bar.slotBarId, java.util.Collections.unmodifiableMap(slots));
            }
        }
        if (p.categories.isEmpty()) {
            // sent again with slot bars only (seen while the player opened windows): the items stay
            return;
        }
        items.clear();
        for (MenuCategoryInitializationCommand c : p.categories) {
            for (MenuItemInitializationCommand i : c.menuItems) {
                if (i.status == null) {
                    continue;
                }
                MenuItemStatusCommand st = i.status;
                MenuItemTimerCommand t = i.timer;
                // an item can sit in several categories ("buy_now" repeats ammunition): the first one wins
                items.putIfAbsent(st.menuItemId, new WorldSnapshot.Item(st.menuItemId, c.categoryId, st.counterValue,
                        st.maxCounterValue, st.selected, st.available, st.activatable, st.buyable, st.blocked, st.visible,
                        t != null && t.timerState != null ? t.timerState.timerStateValue : TimerStateModule.TIMERSTATE_READY,
                        t != null ? t.time : 0, t != null ? t.maxTime : 0, nanos,
                        i.cooldownGroup != null ? i.cooldownGroup.typeValue : -1));
            }
        }
    }

    private void updateItem(MenuItemStatusCommand st) {
        WorldSnapshot.Item old = items.get(st.menuItemId);
        String category = old != null ? old.category() : "";
        if (st.selected && !category.isEmpty()) {
            // one selected item per category, like the client's item bar
            items.replaceAll((k, v) -> v.selected() && category.equals(v.category()) && !k.equals(st.menuItemId)
                    ? withSelected(v, false) : v);
        }
        items.put(st.menuItemId, new WorldSnapshot.Item(st.menuItemId, category, st.counterValue, st.maxCounterValue,
                st.selected, st.available, st.activatable, st.buyable, st.blocked, st.visible,
                old != null ? old.timerState() : TimerStateModule.TIMERSTATE_READY, old != null ? old.timerTime() : 0,
                old != null ? old.timerMax() : 0, old != null ? old.timerNanos() : 0, old != null ? old.cooldownGroup() : -1));
    }

    private static WorldSnapshot.Item withSelected(WorldSnapshot.Item i, boolean selected) {
        return new WorldSnapshot.Item(i.id(), i.category(), i.counter(), i.maxCounter(), selected, i.available(),
                i.activatable(), i.buyable(), i.blocked(), i.visible(), i.timerState(), i.timerTime(), i.timerMax(),
                i.timerNanos(), i.cooldownGroup());
    }

    private static WorldSnapshot.Item withTimer(WorldSnapshot.Item i, boolean activatable, TimerStateModule state,
                                                double time, double maxTime, long nanos) {
        return new WorldSnapshot.Item(i.id(), i.category(), i.counter(), i.maxCounter(), i.selected(), i.available(),
                activatable, i.buyable(), i.blocked(), i.visible(),
                state != null ? state.timerStateValue : TimerStateModule.TIMERSTATE_READY, time, maxTime, nanos,
                i.cooldownGroup());
    }

    /** Like the client's {@code UpdateMenuItemCooldownGroupTimerCommand}: every item of the group gets the timer. */
    private void updateGroupTimer(MenuItemCooldownGroupTimerCommand t, long nanos) {
        if (t.cooldownType == null) {
            return;
        }
        int group = t.cooldownType.typeValue;
        items.replaceAll((k, v) -> v.cooldownGroup() == group
                ? withTimer(v, v.activatable(), t.timerState, t.time, t.maxTime, nanos) : v);
    }

    private void updateTimer(MenuItemTimerCommand t, long nanos) {
        WorldSnapshot.Item i = items.get(t.menuItemId);
        if (i == null) {
            return;
        }
        items.put(t.menuItemId, withTimer(i, t.activatable, t.timerState, t.time, t.maxTime, nanos));
    }

    /**
     * One reward log line: {@code CRE|URI|HON|EP|<gained>|<total>…}; items {@code LOT|BAT|ROK|AMI|<item>|<amount>};
     * {@code XEN|<amount>} (extra energy); {@code LOG|<gained>|<total>} (log disks).
     */
    /**
     * One line of the game's own log, as the client shows it over its map (the feed on the map is the game's own
     * log): an amount of a currency or an item gained or lost ({@code item} the client's key: «uridium»,
     * «credits», «experience», «honor» or the item's id), or a plain line of the server ({@code text}).
     */
    public record GameNote(long nanos, String item, double amount, String text) {
    }

    private final java.util.concurrent.ConcurrentLinkedDeque<GameNote> notes = new java.util.concurrent.ConcurrentLinkedDeque<>();
    static final int NOTES_KEPT = 30;

    private void note(GameNote n) {
        notes.addLast(n);
        while (notes.size() > NOTES_KEPT) {
            notes.pollFirst();
        }
    }

    /** The game's last lines, oldest first (the last {@link #NOTES_KEPT}). */
    public java.util.List<GameNote> gameNotes() {
        return java.util.List.copyOf(notes);
    }

    private long noteNanos;

    private void reward(String[] a) {
        String item = switch (a[3]) {
            case "CRE" -> "credits";
            case "URI" -> "uridium";
            case "HON" -> "honor";
            case "EP" -> "experience";
            case "XEN" -> "extra_energy";
            case "LOG" -> "log_disk";
            case "LOT", "BAT", "ROK", "AMI" -> a[4];
            default -> null;
        };
        double amount = switch (a[3]) {
            case "LOT", "BAT", "ROK", "AMI" -> a.length >= 6 ? parseDouble(a[5], 0) : 0;
            default -> parseDouble(a[4], 0);
        };
        if (item != null && amount != 0) {
            note(new GameNote(noteNanos, item, amount, null));
        }
        switch (a[3]) {
            case "CRE" -> gainedCredits += Math.max(0, parseDouble(a[4], 0));
            case "URI" -> gainedUridium += Math.max(0, parseDouble(a[4], 0));
            case "HON" -> gainedHonor += parseDouble(a[4], 0);
            case "EP" -> gainedExperience += Math.max(0, parseDouble(a[4], 0));
            case "LOT", "BAT", "ROK", "AMI" -> {
                if (a.length >= 6) {
                    loot.merge(a[4], Math.max(0, parseDouble(a[5], 0)), Double::sum);
                }
            }
            // XEN is extra energy (the client's BOX_CONTENT_EXTRA_ENERGY), not xenomit (an ore in the hold)
            case "XEN" -> loot.merge("extra_energy", Math.max(0, parseDouble(a[4], 0)), Double::sum);
            case "LOG" -> loot.merge("log_disk", Math.max(0, parseDouble(a[4], 0)), Double::sum);
            default -> {
                // other notices (booty keys opening, messages)
            }
        }
    }

    // ---- legacy text commands ("0|A|c|1600"), see docs/recon/STAGE3.md ----

    /** How long an insta-shield's flash keeps a ship unhurt. */
    static final long ISH_NANOS = 3_000_000_000L;

    private void legacy(String message, long nanos) {
        noteNanos = nanos;
        String[] a = message.split("\\|", -1);
        if (a.length < 2) {
            return;
        }
        switch (a[1]) {
            case "LM" -> {
                // reward log: 0|LM|ST|CRE|<gained>|<total>, URI and HON alike, EP|<gained>|<total>|<level>
                if (a.length >= 5 && "ST".equals(a[2])) {
                    reward(a);
                }
                if (a.length >= 6 && "ST".equals(a[2])) {
                    double total = parseDouble(a[5], -1);
                    if (total >= 0) {
                        switch (a[3]) {
                            case "CRE" -> balance(total, hero.uridium);
                            case "URI" -> balance(hero.credits, total);
                            case "HON" -> hero.honor = total;
                            case "EP" -> {
                                hero.experience = total;
                                if (a.length >= 7) {
                                    hero.level = parseInt(a[6], hero.level);
                                }
                            }
                            default -> {
                                // ammunition, loot and ore messages
                            }
                        }
                    }
                }
            }
            case "v" -> {
                // ROCKET_ATTACK: 0|v|attacker|target|H(hit)|…
                if (a.length >= 4 && parseInt(a[3], 0) == hero.id && hero.id != 0) {
                    heroHitBy.put(parseInt(a[2], 0), nanos);
                }
            }
            case "A" -> {
                if (a.length < 4) {
                    return;
                }
                String key = a[2];
                switch (key) {
                    case "c" -> hero.cargoMax = parseInt(a[3], hero.cargoMax);
                    case "CC" -> hero.config = parseInt(a[3], hero.config);
                    case "v" -> setHeroSpeed(parseInt(a[3], hero.speed), nanos, "message v");
                    case "JV" -> jumpVouchers = parseInt(a[3], jumpVouchers);
                    case "JCPU" -> jumpCpu(a, nanos);
                    // a key of the client's texts; «ttip_block_cooldown» answered a jump CPU still cooling down
                    // (live: a second jump 6 min after the first was refused so, 9.5 min after it went)
                    case "STM" -> {
                        if ("ttip_block_cooldown".equals(a[3])) {
                            jumpBlockedNanos = nanos;
                            log.info("Server: an item is still cooling down");
                        }
                    }
                    // the server's plain lines: a gate's countdown «-=- 15 -=-», «Wave 4», «5 lives left», «Gate completed.»
                    // (for the journal; the connection judges the rest)
                    case "STD" -> {
                        String text = String.join("|", java.util.Arrays.copyOfRange(a, 3, a.length)).strip();
                        log.info("Server: «{}»", text);
                        note(new GameNote(nanos, null, 0, text));
                        lowText(text, nanos);
                    }
                    default -> {
                        if (key.startsWith("BK")) {
                            bootyKeys.put(key, parseInt(a[3], 0));
                        }
                    }
                }
            }
            case "S" -> {
                if (a.length >= 4 && "CFG".equals(a[2])) {
                    hero.config = parseInt(a[3], hero.config);
                }
            }
            case "n" -> {
                if (a.length < 4) {
                    return;
                }
                switch (a[2]) {
                    case "w" -> hero.enemyWarning = parseInt(a[3], hero.enemyWarning);
                    case "INV" -> {
                        int id = a.length >= 5 ? parseInt(a[3], 0) : 0;
                        boolean on = a.length >= 5 && parseInt(a[4], 0) != 0;
                        if (id != 0 && id == hero.id) {
                            // our own cloak too (live 2026-11-14 on int1: «0|n|INV|<hero>|1» after the CPU — the bot,
                            // not seeing it, pressed the cloak again every 15 s)
                            hero.cloaked = on;
                        }
                        ShipState s = id != 0 ? ships.get(id) : null;
                        if (s != null) {
                            s.cloaked = on;
                        }
                    }
                    case "LSH" -> {
                        ShipState s = a.length >= 5 ? ships.get(parseInt(a[3], 0)) : null;
                        int attacker = a.length >= 5 ? parseInt(a[4], 0) : 0;
                        // our own pet hitting it first is ours too
                        if (s != null && attacker != hero.id && attacker != hero.petId && !inGroup(attacker)) {
                            s.lockedByOther = true;
                        }
                    }
                    case "USH" -> {
                        ShipState s = ships.get(parseInt(a[3], 0));
                        if (s != null) {
                            s.lockedByOther = false;
                        }
                    }
                    // the shield no laser goes through (the client's MapEventsAssembly: «0|n|fx|start|INVINCIBILITY|<id>»,
                    // RESPAWN_PROTECTION alike, the effect 16 commonly called NPC_ISH, till «fx|end»; the Zeta Devourer
                    // wears it — live 2026-11-22 on int1 it was shot at for two hours without losing anything)
                    case "fx" -> {
                        ShipState s = a.length >= 6 ? ships.get(parseInt(a[5], 0)) : null;
                        if (s != null && ("INVINCIBILITY".equals(a[4]) || "RESPAWN_PROTECTION".equals(a[4]))) {
                            if ("start".equals(a[3]) || "end".equals(a[3])) {
                                invincible(s, "start".equals(a[3]));
                            }
                        }
                    }
                    // the insta-shield's flash (INSTA_SHIELD 84, commonly called ISH: a passing effect, ISH-01 holds ~3 s)
                    case "ISH" -> {
                        ShipState s = ships.get(parseInt(a[3], 0));
                        if (s != null) {
                            s.invincibleUntil = Math.max(s.invincibleUntil, nanos + ISH_NANOS);
                        }
                    }
                    default -> {
                        // titles, drones, messages: not part of the model
                    }
                }
            }
            default -> {
                // other legacy commands are UI only
            }
        }
    }

    private boolean inGroup(int id) {
        return group.members().stream().anyMatch(m -> m.id() == id);
    }

    private static double parseDouble(String s, double fallback) {
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static int parseInt(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** Area hits (no target lock) also carry the maximum values (client: {@code AttackHitNoLockCommandHandler}). */
    private void hitNoLock(AttackHitNoLockCommand p) {
        if (p.victimId == hero.id) {
            hero.health = hero.health.withHp(p.victimHitpoints, p.victimMaxHitpoints)
                    .withShield(p.victimShield, p.victimMaxShield).withNanoHull(p.victimNanoHull, p.victimMaxNanohull);
            return;
        }
        ShipState s = ships.get(p.victimId);
        if (s != null) {
            s.health = s.health.withHp(p.victimHitpoints, p.victimMaxHitpoints)
                    .withShield(p.victimShield, p.victimMaxShield).withNanoHull(p.victimNanoHull, p.victimMaxNanohull);
        }
    }

    // ---- own pet ----

    private WorldSnapshot.Pet pet(boolean owned, boolean alive, boolean hasFuel, boolean active, int id, String name,
                                  int level, Health health, int fuel, int fuelMax, double heat, double heatMax,
                                  int gear) {
        return new WorldSnapshot.Pet(owned, alive, hasFuel, active, id, name, level, health, fuel, fuelMax, heat, heatMax,
                gear, pet.gearNanos(), pet.gears(), pet.repairCost(), pet.comboRepair(), pet.locatorX(), pet.locatorY(),
                pet.locatorNanos(), pet.locatorNoneNanos(), pet.locatorTargets(), pet.locatorTargetsNanos());
    }

    /** Locator points within this of the map's corner mean «nothing found». */
    static final int LOCATOR_CORNER = 500;

    private WorldSnapshot.Pet petLocator(int x, int y, long nanos) {
        return petLocator(x, y, nanos, pet.locatorNoneNanos());
    }

    private WorldSnapshot.Pet petLocator(int x, int y, long nanos, long noneNanos) {
        WorldSnapshot.Pet p = pet;
        return new WorldSnapshot.Pet(p.owned(), p.alive(), p.hasFuel(), p.active(), p.id(), p.name(), p.level(),
                p.health(), p.fuel(), p.fuelMax(), p.heat(), p.heatMax(), p.gear(), p.gearNanos(), p.gears(),
                p.repairCost(), p.comboRepair(), x, y, nanos, noneNanos, p.locatorTargets(), p.locatorTargetsNanos());
    }

    private WorldSnapshot.Pet petTargets(List<Integer> targets, long nanos) {
        WorldSnapshot.Pet p = pet;
        return new WorldSnapshot.Pet(p.owned(), p.alive(), p.hasFuel(), p.active(), p.id(), p.name(), p.level(),
                p.health(), p.fuel(), p.fuelMax(), p.heat(), p.heatMax(), p.gear(), p.gearNanos(), p.gears(),
                p.repairCost(), p.comboRepair(), p.locatorX(), p.locatorY(), p.locatorNanos(), p.locatorNoneNanos(),
                List.copyOf(targets), nanos);
    }

    private WorldSnapshot.Pet petWith(long gearNanos, java.util.Set<Integer> gears, int repairCost, boolean comboRepair) {
        WorldSnapshot.Pet p = pet;
        return new WorldSnapshot.Pet(p.owned(), p.alive(), p.hasFuel(), p.active(), p.id(), p.name(), p.level(),
                p.health(), p.fuel(), p.fuelMax(), p.heat(), p.heatMax(), p.gear(), gearNanos, gears, repairCost, comboRepair,
                p.locatorX(), p.locatorY(), p.locatorNanos(), p.locatorNoneNanos(), p.locatorTargets(),
                p.locatorTargetsNanos());
    }

    private WorldSnapshot.Pet withPetHealth(Health h) {
        ShipState s = ships.get(pet.id());
        if (s != null) {
            s.health = h;
        }
        return pet(true, pet.alive(), pet.hasFuel(), pet.active(), pet.id(), pet.name(), pet.level(), h, pet.fuel(),
                pet.fuelMax(), pet.heat(), pet.heatMax(), pet.gear());
    }

    /** Full status of a pet: the own one (known from {@code PetHeroActivationCommand}) or another player's. */
    private void petStatus(PetStatusCommand p) {
        Health h = new Health(p.petHitPoints, p.petHitPointsMax, p.petShieldEnergyNow, p.petShieldEnergyMax, -1, -1);
        ShipState s = ships.get(p.petId);
        if (s != null) {
            s.health = h;
        }
        // statuses of other players' pets arrive too, even before the own pet is launched
        if (pet.id() != 0 && p.petId == pet.id()) {
            pet = pet(true, pet.alive(), p.petCurrentFuel > 0, pet.active(), p.petId,
                    p.petName.isEmpty() ? pet.name() : p.petName, p.petLevel, h, p.petCurrentFuel, p.petMaxFuel,
                    pet.heat(), pet.heatMax(), pet.gear());
        }
    }

    // ---- group ----

    private static Health health(HealthModule h) {
        return new Health(h.hp, h.hpMax, h.shield, h.shieldMax, h.nanoHull, h.nanoHullMax);
    }

    private void initGroup(GroupInitializationCommand p) {
        List<Member> members = new ArrayList<>();
        for (GroupMemberInitializationCommand m : p.members) {
            LocationModule loc = m.location;
            HealthModule hp = m.health;
            orbit.protocol.gen.TargetModule t = m.target;
            orbit.protocol.gen.RaidGateGameStageModule raid = m.raidGateGameStage;
            members.add(new Member(m.id, m.name, m.level, m.faction != null ? m.faction.faction : 0,
                    loc != null ? loc.mapId : 0, loc != null ? loc.x : 0, loc != null ? loc.y : 0,
                    hp != null ? health(hp) : Health.UNKNOWN, m.loggedOut, m.cloaked,
                    t == null || t.name == null ? "" : t.name, t == null || t.health == null ? Health.UNKNOWN : health(t.health),
                    raid != null && raid.isInGate, raid != null ? raid.gameStage : 0));
        }
        group = new Group(p.id, p.leaderId, List.copyOf(members));
        invitations.removeIf(WorldSnapshot.Invitation::incoming); // in a group: the invitations to us are over
    }

    private final List<WorldSnapshot.Invitation> invitations = new ArrayList<>();
    private final Map<Integer, WorldSnapshot.Contact> contacts = new java.util.TreeMap<>();
    private final Map<String, WorldSnapshot.Mine> mines = new LinkedHashMap<>();
    private final Map<String, WorldSnapshot.Booster> boosters = new java.util.TreeMap<>();
    private final Map<String, Double> boosterTotals = new LinkedHashMap<>();
    private boolean boostersKnown;

    private void boosters(orbit.protocol.gen.AttributeBoosterUpdateCommand p, long nanos) {
        boostersKnown = true;
        if (!p.boostedAttributes.isEmpty()) {
            boosterTotals.clear();
            p.boostedAttributes.forEach(a -> boosterTotals.put(a.attributeType, (double) a.value));
        }
        for (orbit.protocol.gen.BoosterDetailModule d : p.boostedDetailsUpdate) {
            WorldSnapshot.Booster b = switch (d) {
                case orbit.protocol.gen.BoosterPlayerDetailModule pl -> new WorldSnapshot.Booster(d.lootId, "player", pl.secondsLeft, nanos, 1);
                case orbit.protocol.gen.BoosterEquipmentDetailModule eq -> new WorldSnapshot.Booster(d.lootId, "equipment", -1, nanos, eq.amount);
                case orbit.protocol.gen.BoosterSharedDetailModule sh -> new WorldSnapshot.Booster(d.lootId, "shared", -1, nanos, sh.numberOfBoosters);
                case orbit.protocol.gen.BoosterBattleStationDetailModule bs -> new WorldSnapshot.Booster(d.lootId, "station", -1, nanos, Math.round(bs.percentage));
                default -> new WorldSnapshot.Booster(d.lootId, "other", -1, nanos, 1);
            };
            boosters.put(boosterKey(d), b);
        }
        p.boostedDetailsRemove.forEach(d -> boosters.remove(boosterKey(d)));
    }

    /**
     * Boosters are kept by loot id and kind: a group's shared DMG-B02 is another entry than the hero's own timed
     * DMG-B02, and one does not overwrite or remove the other (live 2026-12-01 the shared one hid the own one, and
     * the bot bought the booster again and again).
     */
    private static String boosterKey(orbit.protocol.gen.BoosterDetailModule d) {
        return d.lootId + "|" + d.getClass().getSimpleName();
    }

    /** The active boosters by loot id; of several kinds under one id the hero's own timed one wins. */
    private Map<String, WorldSnapshot.Booster> activeBoosters() {
        Map<String, WorldSnapshot.Booster> out = new java.util.TreeMap<>();
        for (WorldSnapshot.Booster b : boosters.values()) {
            out.merge(b.lootId(), b, (a, c) -> "player".equals(c.kind()) && !"player".equals(a.kind()) ? c : a);
        }
        return Map.copyOf(out);
    }

    /** One contact list entry: its types (friend, clan member…) and attributes (name, clan, online, current map). */
    private void contact(orbit.protocol.gen.ContactListEntryModule e) {
        if (e.attributeCommand == null) {
            return;
        }
        int id = e.attributeCommand.userId;
        WorldSnapshot.Contact old = contacts.get(id);
        String name = old != null ? old.name() : "";
        String tag = old != null ? old.clanTag() : "";
        boolean online = old != null && old.online();
        int map = old != null ? old.mapId() : 0;
        for (orbit.protocol.gen.ContactListEntryAttributeBaseModule a : e.attributeCommand.attributes) {
            if (a instanceof orbit.protocol.gen.ContactListEntryAttributeNameModule n) {
                name = n.userName;
            } else if (a instanceof orbit.protocol.gen.ContactListEntryAttributeClanTagModule c) {
                tag = c.clanTag;
            } else if (a instanceof orbit.protocol.gen.ContactListEntryAttributeOnlineModule o) {
                online = o.online;
            } else if (a instanceof orbit.protocol.gen.ContactListEntryAttributeMapModule m) {
                map = m.currentMap;
            }
        }
        boolean friend = old != null && old.friend();
        boolean clan = old != null && old.clanMember();
        if (e.typeCommand != null) {
            friend = false;
            clan = false;
            for (orbit.protocol.gen.ContactListEntryTypeModule t : e.typeCommand.contactEntryTypes) {
                friend |= t.entryType == orbit.protocol.gen.ContactListEntryTypeModule.CONTACTLISTENTRYTYPE_FRIEND;
                clan |= t.entryType == orbit.protocol.gen.ContactListEntryTypeModule.CONTACTLISTENTRYTYPE_CLAN_MEMBER;
            }
        }
        contacts.put(id, new WorldSnapshot.Contact(id, name, tag, online, friend, clan, map));
    }

    private void updateGroupMember(GroupMemberUpdateCommand p) {
        List<Member> members = new ArrayList<>(group.members());
        for (int i = 0; i < members.size(); i++) {
            Member m = members.get(i);
            if (m.id() != p.playerId) {
                continue;
            }
            for (PlayerAttributeModule a : p.updates) {
                m = switch (a) {
                    case LocationModule l -> m.at(l.mapId, l.x, l.y);
                    case HealthModule h -> m.with(health(h));
                    case LevelModule l -> m.level(l.level);
                    case MemberLoggedOutModule l -> m.out(l.loggedOut);
                    case CloakDeviceActivityModule c -> m.cloak(c.active);
                    case orbit.protocol.gen.TargetModule t -> m.withTarget(t.name == null ? "" : t.name,
                            t.health == null ? Health.UNKNOWN : health(t.health));
                    case orbit.protocol.gen.RaidGateGameStageModule r -> m.raid(r.isInGate, r.gameStage);
                    default -> m;
                };
            }
            members.set(i, m);
        }
        group = new Group(group.id(), group.leaderId(), List.copyOf(members));
    }

    /** Everything that belongs to the current map; the hero and the group survive a map change. */
    private void clearMap() {
        zonesReady = false;
        boxCheck = null; // the check's boxes belong to the map the client leaves
        quests.clearMap();
        activatable.clear();
        mines.clear();
        jumpingTo = 0;
        ships.clear();
        dealt.clear();
        received.clear();
        taken.clear();
        kills.clear();
        collectables.clear();
        portals.clear();
        assets.clear();
        zones.clear();
        hero.selectedId = 0;
        hero.attackTargetId = 0;
        heroHitBy.clear();
        hero.petId = 0;
        hero.beacon = Beacon.NONE;
    }
}
