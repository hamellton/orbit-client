package orbit.app.update;

import java.util.ArrayList;
import java.util.List;

/**
 * The little script that installs a downloaded release after the program has closed (docs/UPDATE.md), as a self-updating
 * program does: wait for this process to end, put the program's {@code lib} and {@code bin} aside as
 * {@code *.prev-<time>}, move the new ones in (the old ones back when a move fails), remove the stop files of the accounts
 * it starts and start the program again with them. The working folder ({@code local/}, {@code logs/}) is never touched.
 */
final class Restart {

    private Restart() {
    }

    /**
     * The program's arguments for the start after the update: the account manager with the accounts that ran (other
     * options kept); any other mode as it was started.
     */
    static List<String> arguments(List<String> original, List<String> accounts) {
        if (!original.isEmpty() && !original.get(0).equals("manager")) {
            return List.copyOf(original);
        }
        List<String> out = new ArrayList<>();
        out.add("manager");
        for (int i = original.isEmpty() ? 0 : 1; i < original.size(); i++) {
            if (original.get(i).equals("--account")) {
                i++; // the accounts that ran are added below
                continue;
            }
            out.add(original.get(i));
        }
        for (String a : accounts) {
            out.add("--account");
            out.add(a);
        }
        return out;
    }

    /** For a Unix shell (Linux, macOS). */
    static String unix(long pid, String workDir, String appDir, String newDir, String stamp, List<String> accounts,
                       List<String> args) {
        StringBuilder s = new StringBuilder();
        s.append("#!/bin/sh\n");
        s.append("# Installs a bot update once the program has closed (written by the program itself).\n");
        s.append("i=0; while kill -0 ").append(pid).append(" 2>/dev/null && [ $i -lt 600 ]; do sleep 1; i=$((i+1)); done\n");
        s.append("cd ").append(q(workDir)).append(" || exit 1\n");
        s.append("app=").append(q(appDir)).append("; new=").append(q(newDir)).append("; ts=").append(stamp).append('\n');
        s.append("if mv \"$app/lib\" \"$app/lib.prev-$ts\"; then\n");
        s.append("  if mv \"$app/bin\" \"$app/bin.prev-$ts\" && mv \"$new/lib\" \"$app/lib\" && mv \"$new/bin\" \"$app/bin\"; then\n");
        s.append("    chmod +x \"$app/bin/\"* 2>/dev/null\n");
        s.append("    echo \"update installed $ts\"\n");
        s.append("  else\n");
        s.append("    echo \"update failed, the old program kept\"\n");
        s.append("    if [ -d \"$app/lib.prev-$ts\" ]; then rm -rf \"$app/lib\"; mv \"$app/lib.prev-$ts\" \"$app/lib\"; fi\n");
        s.append("    if [ -d \"$app/bin.prev-$ts\" ]; then rm -rf \"$app/bin\"; mv \"$app/bin.prev-$ts\" \"$app/bin\"; fi\n");
        s.append("  fi\n");
        s.append("fi\n");
        for (String a : accounts) {
            s.append("rm -f ").append(q("local/stop-" + a)).append('\n');
        }
        s.append("mkdir -p logs\n");
        StringBuilder cmd = new StringBuilder("\"$app/bin/orbit\"");
        for (String a : args) {
            cmd.append(' ').append(q(a));
        }
        s.append("if command -v setsid >/dev/null 2>&1; then\n");
        s.append("  setsid ").append(cmd).append(" >> logs/console.log 2>&1 < /dev/null &\n");
        s.append("else\n");
        s.append("  nohup ").append(cmd).append(" >> logs/console.log 2>&1 < /dev/null &\n");
        s.append("fi\n");
        return s.toString();
    }

    /** For Windows ({@code cmd}). */
    static String windows(long pid, String workDir, String appDir, String newDir, String stamp, List<String> accounts,
                          List<String> args) {
        String app = appDir;
        String lib = app + "\\lib";
        String bin = app + "\\bin";
        String libPrev = "lib.prev-" + stamp;
        String binPrev = "bin.prev-" + stamp;
        StringBuilder s = new StringBuilder();
        String log = "\"" + app + "\\update\\install-update.log\"";
        s.append("@echo off\r\n");
        s.append("rem Installs a bot update once the program has closed (written by the program itself).\r\n");
        s.append("rem Started hidden, with no console to read: every step goes into install-update.log.\r\n");
        s.append("echo %date% %time% waiting for the program (pid ").append(pid).append(") to close >> ").append(log).append("\r\n");
        s.append("set n=0\r\n");
        s.append(":wait\r\n");
        s.append("tasklist /FI \"PID eq ").append(pid).append("\" /NH 2>nul | find \" ").append(pid).append(" \" >nul\r\n");
        s.append("if errorlevel 1 goto gone\r\n");
        s.append("set /a n+=1\r\n");
        s.append("if %n% geq 600 goto gone\r\n");
        s.append("ping -n 2 127.0.0.1 >nul\r\n");
        s.append("goto wait\r\n");
        s.append(":gone\r\n");
        s.append("echo %date% %time% program closed, installing >> ").append(log).append("\r\n");
        s.append("cd /d \"").append(workDir).append("\"\r\n");
        // Windows' own error text goes into the log too: the reason a file could not be moved
        s.append("ren \"").append(lib).append("\" ").append(libPrev).append(" 2>> ").append(log).append(" || goto kept\r\n");
        s.append("ren \"").append(bin).append("\" ").append(binPrev).append(" 2>> ").append(log).append(" || goto undo1\r\n");
        s.append("move \"").append(newDir).append("\\lib\" \"").append(lib).append("\" >nul 2>> ").append(log).append(" || goto undo2\r\n");
        s.append("move \"").append(newDir).append("\\bin\" \"").append(bin).append("\" >nul 2>> ").append(log).append(" || goto undo3\r\n");
        s.append("echo %date% %time% update installed ").append(stamp).append(" >> ").append(log).append("\r\n");
        s.append("goto start\r\n");
        s.append(":undo3\r\n");
        s.append("rmdir /s /q \"").append(lib).append("\"\r\n");
        s.append(":undo2\r\n");
        s.append("ren \"").append(app).append('\\').append(binPrev).append("\" bin\r\n");
        s.append(":undo1\r\n");
        s.append("ren \"").append(app).append('\\').append(libPrev).append("\" lib\r\n");
        s.append("echo %date% %time% update failed, the old program kept >> ").append(log).append("\r\n");
        s.append("goto start\r\n");
        s.append(":kept\r\n");
        s.append("echo %date% %time% update failed: the program's files could not be moved, nothing changed >> ").append(log).append("\r\n");
        s.append(":start\r\n");
        for (String a : accounts) {
            s.append("del /q \"local\\stop-").append(a).append("\" 2>nul\r\n");
        }
        s.append("if not exist logs mkdir logs\r\n");
        StringBuilder cmd = new StringBuilder("\"" + bin + "\\orbit.bat\"");
        for (String a : args) {
            cmd.append(" \"").append(a).append('"');
        }
        s.append("echo %date% %time% starting the program again >> ").append(log).append("\r\n");
        s.append("start \"orbit\" /min cmd /c \"").append(cmd).append(" >> logs\\console.log 2>&1\"\r\n");
        return s.toString();
    }

    /** A single-quoted shell word. */
    private static String q(String s) {
        return "'" + s.replace("'", "'\\''") + "'";
    }
}
