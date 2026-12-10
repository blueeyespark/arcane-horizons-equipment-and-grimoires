package com.blueeyespark.schoolequipment.compat;

import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import net.minecraftforge.fml.ModList;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/** Inspect native bytecode resources without linking or initializing optional addon classes.
 * A missing recorded reference is a review warning; successful probes never certify gameplay.
 */
public final class AddonNativeApiDiagnostics {
    private static final String NATIVE = "io/redspace/ironsspellbooks/";
    public record Contract(String mod, String version, String owner, String name, String descriptor) {}
    public record Finding(String mod, String version, String detail) {}
    private AddonNativeApiDiagnostics() {}

    public static List<Finding> inspectInstalled() {
        return inspect(contracts(), id -> ModList.get().getModContainerById(id)
            .map(c -> c.getModInfo().getVersion().toString()).orElse(""),
            path -> AddonNativeApiDiagnostics.class.getClassLoader().getResourceAsStream(path));
    }

    public static List<Finding> inspect(List<Contract> contracts, Function<String,String> versions,
                                       Function<String,InputStream> resources) {
        Map<String,Finding> result = new TreeMap<>();
        for (Contract c : contracts) {
            if (!c.version().equals(versions.apply(c.mod()))) continue;
            if (!c.owner().startsWith(NATIVE) || c.owner().contains("..") || c.owner().contains("\\"))
                throw new IllegalArgumentException("Only native Iron resource contracts are allowed");
            String reason = null;
            try (InputStream in = resources.apply(c.owner() + ".class")) {
                if (in == null) reason = "missing native class " + c.owner().substring(NATIVE.length());
                else if (!c.name().isEmpty()) {
                    // Recorded method contracts are constructors, which cannot be inherited.
                    if (!c.name().equals("<init>")) throw new IllegalArgumentException("Expected constructor contract");
                    boolean[] found = {false};
                    new ClassReader(in).accept(new ClassVisitor(Opcodes.ASM9) {
                        @Override public MethodVisitor visitMethod(int access, String name, String descriptor,
                                                                    String signature, String[] exceptions) {
                            if (c.name().equals(name) && c.descriptor().equals(descriptor)) found[0] = true;
                            return null;
                        }
                    }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                    if (!found[0]) reason = "missing native constructor " + c.owner().substring(NATIVE.length())
                        + c.descriptor();
                }
            } catch (java.io.IOException | RuntimeException | LinkageError failure) {
                reason = "native reference inspection unavailable: " + failure.getClass().getSimpleName();
            }
            if (reason != null) result.put(c.mod() + "|" + reason, new Finding(c.mod(),c.version(),reason));
        }
        return List.copyOf(result.values());
    }

    private static List<Contract> contracts() {
        String path = "/assets/school_equipment_complements/compatibility/native_addon_contracts.json";
        try (InputStream in = AddonNativeApiDiagnostics.class.getResourceAsStream(path)) {
            if (in == null) throw new IllegalStateException("Missing packaged addon reference contracts");
            var root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            List<Contract> result = new ArrayList<>();
            for (var entry : root.getAsJsonArray("contracts")) {
                var c = entry.getAsJsonObject();
                result.add(new Contract(c.get("mod").getAsString(),c.get("version").getAsString(),
                    c.get("owner").getAsString(),c.get("name").getAsString(),c.get("descriptor").getAsString()));
            }
            return List.copyOf(result);
        } catch (java.io.IOException failure) { throw new IllegalStateException("Cannot read addon contracts",failure); }
    }
}
