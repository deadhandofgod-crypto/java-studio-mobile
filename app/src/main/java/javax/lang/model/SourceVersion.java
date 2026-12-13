package javax.lang.model;

/**
 * Android does not ship the desktop JDK's {@code java.compiler} module. ECJ
 * probes {@code SourceVersion.valueOf("RELEASE_12")} during class-path setup
 * and expects an {@link IllegalArgumentException} on older runtimes, but a
 * missing class escapes that probe as {@link NoClassDefFoundError}.
 *
 * <p>ECJ is run with Java 8 source compatibility here, so this compatibility
 * type deliberately exposes source levels only through RELEASE_11. The probe
 * for RELEASE_12 then takes ECJ's existing Java 11-or-earlier path instead of
 * attempting to open a desktop JRT image.</p>
 *
 * <p>This is not a Java compiler or runtime implementation. It supplies only
 * the enum surface ECJ resolves on Android before compiling user code.</p>
 */
public enum SourceVersion {
    RELEASE_0,
    RELEASE_1,
    RELEASE_2,
    RELEASE_3,
    RELEASE_4,
    RELEASE_5,
    RELEASE_6,
    RELEASE_7,
    RELEASE_8,
    RELEASE_9,
    RELEASE_10,
    RELEASE_11,
}
