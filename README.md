This project contains a reproducer of a change in behavior which was introduced in JDK 25.

Reported via https://bugs.openjdk.org/browse/JDK-8399570, but root cause was the fact that for 
unmodified class-transformation should return null, not the received bytes. 

When a Java Agent performs certain actions, it fails with the following error: 

```
     [exec] FATAL ERROR in native method: processing of -javaagent failed, processJavaStart failed
     [exec] Native frames: (J=compiled Java code, j=interpreted, Vv=VM code, C=native code)
     [exec] V  [libjvm.so+0xa0ee7e]  JavaThread::print_jni_stack()+0xfe
     [exec] V  [libjvm.so+0xaa9360]  jni_FatalError+0x70
     [exec] V  [libjvm.so+0xc2bacc]  JvmtiExport::post_vm_initialized()+0x3dc
     [exec] V  [libjvm.so+0x106dfb7]  Threads::create_vm(JavaVMInitArgs*, bool*)+0x927
     [exec] V  [libjvm.so+0xaab46e]  JNI_CreateJavaVM+0x4e
     [exec] C  [libjli.so+0x3d9f]  JavaMain+0x8f
     [exec] C  [libjli.so+0x8149]  ThreadJavaMain+0x9
     [exec] Exception in thread "main" java.lang.reflect.InvocationTargetException
     [exec]     at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:119)
     [exec]     at java.base/java.lang.reflect.Method.invoke(Method.java:565)
     [exec]     at java.instrument/sun.instrument.InstrumentationImpl.loadClassAndStartAgent(InstrumentationImpl.java:544)
     [exec]     at java.instrument/sun.instrument.InstrumentationImpl.loadClassAndCallPremain(InstrumentationImpl.java:556)
     [exec] Caused by: java.lang.ClassCircularityError: java/lang/WeakPairMap$Pair$Weak
     [exec]     at java.base/java.lang.WeakPairMap$Pair.weak(WeakPairMap.java:201)
     [exec]     at java.base/java.lang.WeakPairMap.putIfAbsent(WeakPairMap.java:123)
     [exec]     at java.base/java.lang.Module.implAddReads(Module.java:550)
     [exec]     at java.base/java.lang.Module.implAddReads(Module.java:511)
     [exec]     at java.base/java.lang.System$1.addReads(System.java:2067)
     [exec]     at java.base/jdk.internal.module.Modules.addReads(Modules.java:88)
     [exec]     at java.base/java.lang.reflect.Proxy$ProxyBuilder.lambda$getDynamicModule$0(Proxy.java:833)
     [exec]     at java.base/jdk.internal.loader.AbstractClassLoaderValue$Memoizer.get(AbstractClassLoaderValue.java:329)
     [exec]     at java.base/jdk.internal.loader.AbstractClassLoaderValue.computeIfAbsent(AbstractClassLoaderValue.java:205)
     [exec]     at java.base/java.lang.reflect.Proxy$ProxyBuilder.getDynamicModule(Proxy.java:823)
     [exec]     at java.base/java.lang.reflect.Proxy$ProxyBuilder.proxyClassContext(Proxy.java:756)
     [exec]     at java.base/java.lang.reflect.Proxy$ProxyBuilder.<init>(Proxy.java:563)
     [exec]     at java.base/java.lang.reflect.Proxy$ProxyBuilder.<init>(Proxy.java:568)
     [exec]     at java.base/java.lang.reflect.Proxy.lambda$getProxyConstructor$0(Proxy.java:390)
     [exec]     at java.base/jdk.internal.loader.AbstractClassLoaderValue$Memoizer.get(AbstractClassLoaderValue.java:329)
     [exec]     at java.base/jdk.internal.loader.AbstractClassLoaderValue.computeIfAbsent(AbstractClassLoaderValue.java:205)
     [exec]     at java.base/java.lang.reflect.Proxy.getProxyConstructor(Proxy.java:388)
     [exec]     at java.base/java.lang.reflect.Proxy.newProxyInstance(Proxy.java:924)
     [exec]     at java.base/sun.reflect.annotation.AnnotationParser.annotationForMap(AnnotationParser.java:297)
     [exec]     at java.base/sun.reflect.annotation.AnnotationParser.parseAnnotation2(AnnotationParser.java:287)
     [exec]     at java.base/sun.reflect.annotation.AnnotationParser.parseAnnotations2(AnnotationParser.java:120)
     [exec]     at java.base/sun.reflect.annotation.AnnotationParser.parseSelectAnnotations(AnnotationParser.java:101)
     [exec]     at java.base/sun.reflect.annotation.AnnotationType.<init>(AnnotationType.java:139)
     [exec]     at java.base/sun.reflect.annotation.AnnotationType.getInstance(AnnotationType.java:84)
     [exec]     at java.base/sun.reflect.annotation.AnnotationParser.parseAnnotation2(AnnotationParser.java:261)
     [exec]     at java.base/sun.reflect.annotation.AnnotationParser.parseAnnotations2(AnnotationParser.java:120)
     [exec]     at java.base/sun.reflect.annotation.AnnotationParser.parseAnnotations(AnnotationParser.java:72)
     [exec]     at java.base/java.lang.Class.createAnnotationData(Class.java:3671)
     [exec]     at java.base/java.lang.Class.annotationData(Class.java:3660)
     [exec]     at java.base/java.lang.Class.getAnnotation(Class.java:3543)
     [exec]     at java.base/java.lang.reflect.AnnotatedElement.isAnnotationPresent(AnnotatedElement.java:291)
     [exec]     at java.base/java.lang.Class.isAnnotationPresent(Class.java:3553)
     [exec]     at net.bytebuddy/testagent.TestAgent$Default.<clinit>(Unknown Source)
     [exec]     at net.bytebuddy/testagent.TestAgent.premain(Unknown Source)
     [exec]     at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:104)
     [exec]     ... 3 more
     [exec] *** java.lang.instrument ASSERTION FAILED ***: "!errorOutstanding" with message Outstanding error when calling method in invokeJavaAgentMainMethod at open/src/java.instrument/share/native/libinstrument/JPLISAgent.c line: 627
     [exec] *** java.lang.instrument ASSERTION FAILED ***: "success" with message invokeJavaAgentMainMethod failed at open/src/java.instrument/share/native/libinstrument/JPLISAgent.c line: 466
     [exec] *** java.lang.instrument ASSERTION FAILED ***: "result" with message agent load/premain call failed at open/src/java.instrument/share/native/libinstrument/JPLISAgent.c line: 429
     [exec] Result: 134
```
