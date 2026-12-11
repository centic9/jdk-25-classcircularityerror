package testagent;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;

public class TestAgent {
    public static void premain(String agentArgs, Instrumentation inst) {
        inst.addTransformer(new ClazzLogger());

        new Default();

        System.out.println("Agent started...");
    }

    public static class ClazzLogger implements ClassFileTransformer {
        public byte[] transform(ClassLoader loader, String className, Class redefiningClass, ProtectionDomain domain, byte[] bytes) {
            // returning null here makes it work, returning bytes fails with JDK 25 or newer
            //return bytes;
            return null;
        }
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Proxied {
        String value();
    }

    static class Default {
        static {
            Default.Dispatcher.class.isAnnotationPresent(Proxied.class);
        }

        @Proxied("java.lang.instrument.ClassFileTransformer")
        interface Dispatcher {
        }
    }
}
