/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2026 juicefries
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 */

package cn.jbge.client.launcher;

import io.github.juicefries.fct.sign.ApiSign;
import io.github.juicefries.fct.sign.Uninitialized;
import io.github.juicefries.fct.util.Lock;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Configurator;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NonNull;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class RuntimeContext implements Uninitialized {

    public final static String DEFAULT_LOG_CONFIGURATION_FILE_PATH = "data/jbge-client/logging/log4j.xml";
    public final static String LWJGL = "LWJGL-3.4.3";
    public final static String LWJGL_PARAMETER_NAME = "org.lwjgl.system.SharedLibraryExtractPath";

    private static Logger log;

    private final static String logConfigFilePath = getTheLogConfigFilePathFromVMP();

    private static String homePath;
    private static String[] args = new String[0];

    static Map<String,String> natives = new ConcurrentHashMap<>();

    private final static Lock updateLock = Lock.build(RuntimeContext.class,"RuntimeContextUpdateLock");

    static {
        synchronized (updateLock) {
            natives.put(LWJGL_PARAMETER_NAME,LWJGL);
        }
    }

    public static void initialize(Class<?> launcher,String... args) {
        if (launcher == null) {
            throw new NullPointerException("launcher is null!");
        }
        if (args == null) {
            throw new NullPointerException("args is null!");
        }
        for (var arg : args) {
            if (arg == null) {
                throw new NullPointerException("arg is null!");
            }
        }
        RuntimeContext.args = args.clone();

        var summarize = System.getProperty("JBGE.dev.summarize","");
        String home;
        String user_dir = System.getProperty("user.dir");
        if (Boolean.getBoolean("JBGE.dev")) {
            home = user_dir;
        } else {
            home = getClassStartupPath(launcher,user_dir);
        }
        Path path = Path.of(home,summarize);
        RuntimeContext.homePath = path.toString();


        System.setProperty("JBGE.log.dir",Path.of(homePath,"logs").toString());
        System.setProperty("java.util.logging.manager", "org.apache.logging.log4j.jul.LogManager");
        Configurator.initialize(null,logConfigFilePath);
        log = LogManager.getLogger(RuntimeContext.class);
        log.info("RuntimeContext initialization completed.");
        var logLevel = System.getProperty("JBGE.log.level","INFO");
        log.info("Log output level : {}",logLevel);
        var libLogLevel = System.getProperty("JBGE.library.log.level","WARN");
        log.info("Library log output level : {}",libLogLevel);

        for (String arg : args) {
            if (arg == null) continue;
            if (arg.equals("-x")) {
                System.setProperty("JBGE.log.level", Level.TRACE.name());
                break;
            }
            if (arg.equals("-X")) {
                System.setProperty("JBGE.log.level", Level.TRACE.name());
                break;
            }
        }

        String nativesPath = getNativesPath();

        getNatives().forEach((np,name) -> {
            log.trace("The native release path for {} has been set.",name);
            System.setProperty(np,nativesPath);
        });

        log.info("Home path used : {}",RuntimeContext.getHomePath());
        log.info("Currently used JDK version : {}",System.getProperty("java.version"));
        log.info("Currently used JDK standard version : {}",
                System.getProperty("java.specification.version")
        );
        log.info("Currently used JDK name : {}",System.getProperty("java.vm.name"));
        log.info("Currently used JDK arch : {}",System.getProperty("os.arch"));

        log.info("Currently used JDK bit : {}",System.getProperty("sun.arch.data.model"));
        log.info("args {}", Arrays.toString(getArgs()));
    }

    public static void setNatives(String nativeParameters,String name) {
        if (nativeParameters == null) {
            throw new NullPointerException("nativeParameters is null!");
        }
        if (name == null) {
            throw new NullPointerException("name is null!");
        }
        synchronized (updateLock) {
            natives.put(nativeParameters, name);
        }
    }

    public static String getNativesPath() {
        Path defaultNativesPath = Path.of(homePath,"natives");

        String np = System.getProperty("JBGE.natives.path");
        if (np == null) {
            System.setProperty("JBGE.natives.path",defaultNativesPath.toString());
        }
        return System.getProperty("JBGE.natives.path");
    }

    private static String getClassStartupPath(Class<?> launcher,String defaultPath) {
        try {
            URI uri = launcher.getProtectionDomain().getCodeSource().getLocation().toURI();
            Path location = Paths.get(uri);
            if (Files.isDirectory(location)) {
                return location.toString();
            } else {
                return location.getParent().toString();
            }
        } catch (Exception e) {
            return defaultPath;
        }
    }

    /**
     * Get the specified log configuration file path from VMP.
     * <p>
     *     A utility method.
     *     <br>
     *     When used, get the corresponding VM parameter from {@link System#getProperty(String)}.
     *     <br>
     *     The parameter is {@code log4j.configurationFile},
     *     and if not specified,
     *     {@link #DEFAULT_LOG_CONFIGURATION_FILE_PATH DefaultPath} will be used.
     *     <br>
     *     If {@link System#getProperty(String)} returns null or an empty string,
     *     {@link #DEFAULT_LOG_CONFIGURATION_FILE_PATH DefaultPath} will be returned.
     * </p>
     * @return Returns the path of the specified log configuration file.
     * @since 0.0.1
     * @see #DEFAULT_LOG_CONFIGURATION_FILE_PATH
     */
    public static @NotNull String getTheLogConfigFilePathFromVMP() {
        var path = System.getProperty("log4j.configurationFile");
        if (path == null || path.isBlank()) {
            return DEFAULT_LOG_CONFIGURATION_FILE_PATH;
        }
        return path;
    }

    public static String[] getArgs() {
        return args.clone();
    }

    public static String getHomePath() {
        return homePath;
    }

    @Contract(pure = true)
    @ApiSign.ReadOnly(since = "0.0.1")
    public static @NonNull @Unmodifiable Map<String, String> getNatives() {
        synchronized (updateLock) {
            return Map.copyOf(natives);
        }
    }
}
