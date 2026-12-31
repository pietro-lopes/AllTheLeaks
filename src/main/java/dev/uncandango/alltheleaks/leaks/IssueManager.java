package dev.uncandango.alltheleaks.leaks;

import com.google.common.collect.Sets;
import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.AnnotationHelper;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.config.ATLProperties;
//? if <=1.20.1 {
/*import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.forgespi.language.ModFileScanData;
import org.objectweb.asm.Type;
*///?} else {
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.neoforgespi.language.ModFileScanData;
//?}
//? if >1.21.1
import net.neoforged.fml.loading.FMLLoader;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.VersionRange;

import java.lang.annotation.ElementType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class IssueManager {
    private static final List<String> constructors = new ArrayList<>();
    private static Set<String> mixinAllowed;
    private static Set<String> mixinToCancel;

    /** Only filled in dev, see {@link AllTheLeaks#INDEV} */
    private static LoadingModList modList() {
        //? if <=1.21.1 {
        /*return LoadingModList.get();
        *///?} else {
        return FMLLoader.getCurrent().getLoadingModList();
        //?}
    }

    private static boolean isDedicatedServer() {
        //? if <=1.21.1 {
        /*return FMLEnvironment.dist.isDedicatedServer();
        *///?} else {
        return FMLEnvironment.getDist().isDedicatedServer();
        //?}
    }

    private static Stream<ModFileScanData.AnnotationData> getIssues(ModFileScanData scanData) {
        //? if <=1.20.1 {
        /*return scanData.getAnnotations().stream().filter(ad -> ad.annotationType().equals(Type.getType(Issue.class)));
        *///?} else {
        return scanData.getAnnotatedBy(Issue.class, ElementType.TYPE);
        //?}
    }

    public static Set<String> getMixinToCancel() {
        if (mixinToCancel == null) {
            getAllowedMixins();
        }
        return mixinToCancel;
    }

    public static Set<String> getAllowedMixins() {
        if (mixinAllowed == null) {
            mixinAllowed = Sets.newHashSet();
            mixinToCancel = Sets.newHashSet();
            var scanData = modList().getModFileById(AllTheLeaks.MOD_ID).getFile().getScanResult();
            var dedicatedServer = isDedicatedServer();
            var disableAllFixes = ATLProperties.get().disableAllFixes;
            if (disableAllFixes)
                AllTheLeaks.LOGGER.warn("All fixes are off because disableAllFixes is on in the config, memory leaks are expected");
            getIssues(scanData).forEach(annotation -> {
                String issueId = AnnotationHelper.getValue(annotation, "issueId");
                String modId = AnnotationHelper.getValue(annotation, "modId");
                String flag = AnnotationHelper.getValue(annotation, "config");
                String modAbsent = AnnotationHelper.getValue(annotation, "onlyIfModAbsent");
                if (disableAllFixes && isFix(annotation.memberName(), flag)) {
                    AllTheLeaks.LOGGER.debug("Skipping issue {} from mod {} as all fixes are off!", issueId, modId);
                    return;
                }
                boolean flagActivated;
                if (Objects.equals(flag, "")) {
                    flagActivated = true;
                } else {
                    try {
                        Field configValue = ATLProperties.class.getField(flag);
                        flagActivated = (boolean) configValue.get(ATLProperties.get());
                    } catch (NoSuchFieldException | IllegalAccessException e) {
                        AllTheLeaks.LOGGER.warn("Config property {} does not exist!", flag);
                        return;
                    }
                }
                if (!flagActivated) {
                    AllTheLeaks.LOGGER.debug("Skipping feature {} from mod {} as it's feature flag is not activated!",
                            issueId, modId);
                    return;
                }
                if (modAbsent != null && modList().getModFileById(modAbsent) != null) {
                    AllTheLeaks.LOGGER.debug("Skipping issue {} from mod {} as mod {} is present!", issueId, modId,
                            modAbsent);
                    return;
                }
                Boolean devOnly = AnnotationHelper.getValue(annotation, "devOnly");
                if (devOnly && !AllTheLeaks.INDEV) {
                    AllTheLeaks.LOGGER.debug("Skipping issue {} from mod {} as it's dev only!", issueId, modId);
                    return;
                }
                Boolean solved = AnnotationHelper.getValue(annotation, "solved");
                List<String> extraModDep = AnnotationHelper.getValue(annotation, "extraModDep");
                List<String> extraModDepVersions = AnnotationHelper.getValue(annotation, "extraModDepVersions");

                if (!dedicatedServer && annotation.memberName().contains(".server.mods.")) {
                    AllTheLeaks.LOGGER.debug("Skipping issue {} from mod {} as it is server side only!", issueId,
                            modId);
                    return;
                }
                if (dedicatedServer && annotation.memberName().contains(".client.mods.")) {
                    AllTheLeaks.LOGGER.debug("Skipping issue {} from mod {} as it is client side only!", issueId,
                            modId);
                    return;
                }
                if (solved) {
                    AllTheLeaks.LOGGER.debug("Skipping issue {} from mod {} as it has been solved by mod!", issueId,
                            modId);
                    return;
                }
                String versionRange = AnnotationHelper.getValue(annotation, "versionRange");
                List<String> mixins = AnnotationHelper.getValue(annotation, "mixins");
                List<String> mixinsToCancel = AnnotationHelper.getValue(annotation, "mixinsToCancel");
                var condition = generateCondition(modId, versionRange, annotation.memberName(), extraModDep,
                        extraModDepVersions);
                if (condition.get()) {
                    if (mixins != null && !mixins.isEmpty()) {
                        AllTheLeaks.LOGGER.info("Mixins added to allowed list: {}", mixins);
                        mixinAllowed.addAll(mixins);
                    }
                    if (mixinsToCancel != null && !mixinsToCancel.isEmpty()) {
                        AllTheLeaks.LOGGER.info("Mixins added to cancel list: {}", mixinsToCancel);
                        mixinToCancel.addAll(mixinsToCancel);
                    }
                }
            });
        }
        return mixinAllowed;
    }

    /** Not the tracking, the debug options and the features that have their own option */
    private static boolean isFix(String className, String flag) {
        return className.contains(".alltheleaks.leaks.") || className.contains(".alltheleaks.fix.")
                || className.endsWith(".PlayerReviveFix") || "clearJeiPluginFields".equals(flag);
    }

    public static void initiateIssues() {
        constructors.forEach(ctor -> {
            try {
                var clazz = Class.forName(ctor);
                Method instanceMethod = null;
                try {
                    instanceMethod = clazz.getDeclaredMethod("getInstance");
                } catch (NoSuchMethodException ignore) {
                }
                if (instanceMethod != null) {
                    instanceMethod.invoke(null);
                } else {
                    var ctorClazz = clazz.getDeclaredConstructors()[0];
                    ctorClazz.newInstance();
                }
            } catch (Throwable e) {
                // Expected when a mod renames something, so no error or stack trace that looks like a crash
                var name = ctor.replace("dev.uncandango.alltheleaks.", "");
                var modId = name.replaceAll(".*\\.mods\\.|\\.[^.]*$", "");
                AllTheLeaks.LOGGER.warn(
                        "Skipped {}, it does not seem to support the installed version of {}. This is not a crash, the game will run normally. Report this to AllTheLeaks dev.",
                        name, modId);
                AllTheLeaks.LOGGER.debug("Reason for skipping {}:", name, e);
            }
        });
    }

    public static Supplier<Boolean> generateCondition(String modId, String versionRange, String annotatedClass,
            List<String> extraModDep, List<String> extraModDepVersions) {
        return () -> {
            if (ATLProperties.get().skipMods.contains(modId)) {
                AllTheLeaks.LOGGER.info("Skipping mod \"{}\" as set in config file...", modId);
                return false;
            }
            var mod = modList().getModFileById(modId);
            if (mod != null) {
                try {
                    var range = VersionRange.createFromVersionSpec(versionRange);
                    var modVerString = mod.versionString();
                    var modVer = new DefaultArtifactVersion(modVerString);
                    if (range.containsVersion(modVer) || modVerString.equals("0.0NONE")) {
                        if (!extraModDep.isEmpty()) {
                            for (int i = 0; i < extraModDep.size(); i++) {
                                var dep = modList().getModFileById(extraModDep.get(i));
                                if (dep == null) {
                                    AllTheLeaks.LOGGER.debug("Extra dependency Mod {} is not present in the mod list",
                                            extraModDep.get(i));
                                    AllTheLeaks.LOGGER.debug(
                                            "Class {} will NOT be loaded as extra mod dependecy is not present.",
                                            annotatedClass);
                                    return false;
                                }
                                var rangeDepVer = VersionRange.createFromVersionSpec(extraModDepVersions.get(i));
                                var depVerString = dep.versionString();
                                var depVer = new DefaultArtifactVersion(depVerString);
                                if (rangeDepVer.containsVersion(depVer) || depVerString.equals("0.0NONE")) {
                                    AllTheLeaks.LOGGER.info("Extra dependecy Mod {} matches versions: {} in {}",
                                            extraModDep.get(i), dep.versionString(), extraModDepVersions.get(i));
                                } else {
                                    AllTheLeaks.LOGGER.debug(
                                            "Extra dependecy Mod {} does NOT matches versions: {} in {}",
                                            extraModDep.get(i), dep.versionString(), extraModDepVersions.get(i));
                                    AllTheLeaks.LOGGER.debug(
                                            "Class {} will NOT be loaded as extra mod dependecy does not match.",
                                            annotatedClass);
                                    return false;
                                }
                            }
                        }
                        constructors.add(annotatedClass);
                        AllTheLeaks.LOGGER.info("Class {} will be loaded as it matches versions: {} in {}",
                                annotatedClass, modVer, range);
                        return true;
                    } else {
                        AllTheLeaks.LOGGER.debug(
                                "Class {} will NOT be loaded as mod {} does not match versions: {} in {}",
                                annotatedClass, modId, modVer, range);
                    }
                } catch (Exception e) {
                    AllTheLeaks.LOGGER.error("Error while comparing versions and instantiating class", e);
                }
            } else {
                AllTheLeaks.LOGGER.debug("Class {} will NOT be loaded as mod {} is not present", annotatedClass, modId);
            }
            return false;
        };
    }
}
