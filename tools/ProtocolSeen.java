import java.nio.file.*;
import java.util.*;
import orbit.net.Recording;
import orbit.protocol.*;
/** Counts every recorded packet by type and direction, each recording decoded by its own client build (docs/api/protocol/README.md). */
public class ProtocolSeen {
  public static void main(String[] a) throws Exception {
    Map<String, long[]> c = new TreeMap<>();
    long bad = 0, all = 0;
    List<Path> files = new ArrayList<>();
    try (var w = Files.walk(Path.of(a[0]))) { w.filter(p -> p.toString().endsWith(".dorec")).forEach(files::add); }
    for (Path f : files) {
      List<Recording.PacketRecord> ps = Recording.readPackets(f);
      Registry r = Recorded.registryOf(ps);
      for (Recording.PacketRecord p : ps) {
        if (p.bytes().length < 2) continue;
        all++;
        try {
          Packet x = r == null ? PacketCodec.decode(p.bytes()) : PacketCodec.decode(p.bytes(), r);
          c.computeIfAbsent(x.getClass().getSimpleName(), k -> new long[2])[p.up() ? 0 : 1]++;
        } catch (RuntimeException e) { bad++; }
      }
    }
    System.out.println("== Total: " + all + " packets in " + files.size() + " recordings, not decoded: " + bad);
    for (var e : c.entrySet()) System.out.println(e.getKey() + "\t" + e.getValue()[0] + "\t" + e.getValue()[1]);
  }
}
