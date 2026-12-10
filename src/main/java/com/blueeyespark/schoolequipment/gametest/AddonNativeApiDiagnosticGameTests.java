package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.compat.AddonNativeApiDiagnostics;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;

@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class AddonNativeApiDiagnosticGameTests {
    private static final String OWNER = "io/redspace/ironsspellbooks/fixture/NeverLoaded";
    private AddonNativeApiDiagnosticGameTests() {}

    @GameTest(template="empty") public static void exactVersionsAndNativeConstructors(GameTestHelper h) {
        var writer = new ClassWriter(0);
        writer.visit(Opcodes.V17,Opcodes.ACC_PUBLIC,OWNER,null,"java/lang/Object",null);
        writer.visitMethod(Opcodes.ACC_PUBLIC,"<init>","(I)V",null,null).visitEnd();
        writer.visitEnd();
        AtomicInteger opened = new AtomicInteger(),closed = new AtomicInteger();
        var contracts = List.of(new AddonNativeApiDiagnostics.Contract("fixture","1",OWNER,"<init>","(I)V"),
            new AddonNativeApiDiagnostics.Contract("fixture","1",OWNER,"<init>","()V"),
            new AddonNativeApiDiagnostics.Contract("fixture","2",OWNER,"<init>","(F)V"),
            new AddonNativeApiDiagnostics.Contract("absent","1",OWNER,"<init>","(D)V"));
        var findings = AddonNativeApiDiagnostics.inspect(contracts,id -> id.equals("fixture") ? "1" : "",path -> {
            opened.incrementAndGet();
            return new ByteArrayInputStream(writer.toByteArray()) {
                @Override public void close() { closed.incrementAndGet(); }
            };
        });
        h.assertTrue(opened.get()==2 && closed.get()==2,"Wrong-version/absent addon was probed, or resource leaked");
        h.assertTrue(findings.size()==1 && findings.get(0).detail().contains("()V"),
            "Native constructor mismatch was missed or available constructor rejected");
        boolean immutable=false;
        try {findings.clear();} catch(UnsupportedOperationException expected) {immutable=true;}
        h.assertTrue(immutable,"Diagnostic findings are mutable");
        h.succeed();
    }

    @GameTest(template="empty") public static void missingApisStayDiagnostics(GameTestHelper h) {
        var c = new AddonNativeApiDiagnostics.Contract("fixture","1",OWNER,"","");
        var missing = AddonNativeApiDiagnostics.inspect(List.of(c),id -> "1",path -> null);
        h.assertTrue(missing.size()==1 && missing.get(0).detail().startsWith("missing native class"),
            "Missing addon reference was silently certified");
        var unreadable = AddonNativeApiDiagnostics.inspect(List.of(
            new AddonNativeApiDiagnostics.Contract("fixture","1",OWNER,"<init>","()V")),id -> "1",
            path -> new ByteArrayInputStream(new byte[]{0,1,2}));
        h.assertTrue(unreadable.size()==1 && unreadable.get(0).detail().contains("unavailable"),
            "Unreadable native bytecode must remain an explicit diagnostic");
        boolean guarded=false;
        try {AddonNativeApiDiagnostics.inspect(List.of(new AddonNativeApiDiagnostics.Contract("fixture","1",
            "other/mod/Unsafe","","")),id -> "1",path -> {throw new AssertionError("Non-native resource opened");});}
        catch(IllegalArgumentException expected) {guarded=true;}
        h.assertTrue(guarded,"Diagnostic probe escaped the native resource boundary");
        // Exercise the packaged contracts against this real runtime. Presence never changes native state.
        h.assertTrue(AddonNativeApiDiagnostics.inspectInstalled()!=null,"Installed addon diagnostics failed");
        h.succeed();
    }
}
