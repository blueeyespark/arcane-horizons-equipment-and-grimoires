import java.io.*;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.VersionRange;

// Use Maven's own ordering/range semantics, including qualifiers and unions.
public class VersionRangeProbe {
    public static void main(String[] args) throws Exception {
        try (var reader = new BufferedReader(new InputStreamReader(System.in, java.nio.charset.StandardCharsets.UTF_8))) {
            for (String line; (line = reader.readLine()) != null;) {
                String[] pair = line.split("\t", -1);
                try {
                    if (pair.length != 2) throw new IllegalArgumentException();
                    System.out.println(VersionRange.createFromVersionSpec(pair[0]).containsVersion(new DefaultArtifactVersion(pair[1])));
                } catch (Exception invalid) { System.out.println("unknown"); }
            }
        }
    }
}
