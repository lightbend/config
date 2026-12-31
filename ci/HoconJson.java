import com.typesafe.config.ConfigFactory;
import com.typesafe.config.ConfigParseOptions;
import com.typesafe.config.ConfigRenderOptions;
import java.io.File;
import java.io.PrintStream;

/** Prints a .conf file, resolved, as JSON: the adapter of the HOCON conformance suite. */
public class HoconJson {
    public static void main(String[] args) throws Exception {
        String json;
        try {
            // a missing include that is not optional is an error, as the specification says
            json = ConfigFactory.parseFile(new File(args[0]), ConfigParseOptions.defaults().setAllowMissing(false))
                    .resolve().root().render(ConfigRenderOptions.concise());
        } catch (Exception | StackOverflowError e) {
            System.err.println(e);
            System.exit(1);
            return;
        }
        // UTF-8 whatever the locale; a lone surrogate has no UTF-8 form, so it
        // goes out as the JSON escape it came in as
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            boolean pair = Character.isHighSurrogate(c) && i + 1 < json.length() && Character.isLowSurrogate(json.charAt(i + 1));
            if (pair) out.append(c).append(json.charAt(++i));
            else if (Character.isSurrogate(c)) out.append(String.format("\\u%04x", (int) c));
            else out.append(c);
        }
        new PrintStream(System.out, true, "UTF-8").println(out);
    }
}
