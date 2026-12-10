import com.blueeyespark.schoolequipment.compat.VersionedRegistryField;
import java.lang.reflect.Field;

/** Provider-selection checks against the actual shared resolver, without optional mod stubs in the product. */
public final class VerifyVersionedRegistryField {
    public static class OldProvider { public static String SOUND = "old"; }
    public static class NewProvider { public static String SOUND = "new"; }
    public static class ChangedType { public static Integer SOUND = 3; }
    public static class InstanceField { public String SOUND = "instance"; }
    public static class PrivateField { private static String SOUND = "private"; }
    public static class InitState { public static int initializations; }
    public static class DeferredProvider {
        public static String SOUND = initialize();
        private static String initialize() { InitState.initializations++; return "deferred"; }
    }
    private static int checks;
    private static void check(boolean passed, String message) {
        checks++;
        if (!passed) throw new AssertionError(message);
    }
    private static Field resolve(Class<?>... providers) {
        String[] owners = java.util.Arrays.stream(providers).map(Class::getName).toArray(String[]::new);
        return VersionedRegistryField.resolve(VerifyVersionedRegistryField.class.getClassLoader(), "SOUND", String.class, owners);
    }
    public static void main(String[] args) throws Exception {
        check(resolve(OldProvider.class).get(null).equals("old"), "Old provider value changed");
        check(resolve(NewProvider.class).get(null).equals("new"), "New provider value changed");
        check(resolve(OldProvider.class, NewProvider.class).getDeclaringClass() == OldProvider.class, "Existing old provider must win");
        Field missingOld = VersionedRegistryField.resolve(VerifyVersionedRegistryField.class.getClassLoader(),
            "SOUND", String.class, "no.such.OptionalProvider", NewProvider.class.getName());
        check(missingOld.getDeclaringClass() == NewProvider.class, "Missing old provider did not fall back");
        check(resolve(ChangedType.class, NewProvider.class).getDeclaringClass() == NewProvider.class, "Wrong field type accepted");
        check(resolve(InstanceField.class, NewProvider.class).getDeclaringClass() == NewProvider.class, "Instance field accepted");
        check(resolve(PrivateField.class, NewProvider.class).getDeclaringClass() == NewProvider.class, "Private field accepted");
        Field deferred = resolve(DeferredProvider.class);
        check(InitState.initializations == 0, "Resolving optional provider eagerly initialized it");
        check(deferred.get(null).equals("deferred") && InitState.initializations == 1, "Reading did not preserve native initialization");
        try {
            resolve(ChangedType.class, InstanceField.class);
            throw new AssertionError("Unsupported signatures must not produce an invented registry value");
        } catch (IllegalStateException expected) {
            check(expected.getSuppressed().length == 2 && expected.getMessage().contains("Unsupported addon registry API"), "Missing signature diagnostics");
        }
        try {
            VersionedRegistryField.resolve(VerifyVersionedRegistryField.class.getClassLoader(), "SOUND", String.class,
                "no.such.OptionalProvider", "no.such.OtherProvider");
            throw new AssertionError("Missing providers must fail explicitly");
        } catch (IllegalStateException expected) {
            check(expected.getSuppressed().length == 2, "Missing provider diagnostics lost");
        }
        System.out.println("PASS " + checks + " shared registry-selection checks; old/new values, signatures and lazy initialization preserved.");
    }
}
