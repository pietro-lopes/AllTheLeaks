package dev.uncandango.alltheleaks.leaks;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.AnnotationHelper;
import net.minecraftforge.fml.loading.FMLPaths;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/** Writes issues.md, a list of everything the mod fixes */
public class IssueSummary {
    public static void generate() {
        var categoryModMap = new HashMap<String, Map<String, Map<String, List<String>>>>();
        var modListOpenEnded = new HashSet<String>();
        IssueManager.getAnnotations().forEach(ad -> {
            var category = ad.memberName().split("\\.")[3];
            categoryModMap.putIfAbsent(category, Maps.newHashMap());
            String modId = AnnotationHelper.getValue(ad, "modId");
            categoryModMap.get(category).putIfAbsent(modId, Maps.newHashMap());
            String versionRange = AnnotationHelper.getValue(ad, "versionRange");
            if (versionRange.endsWith(",)") && category.equals("leaks") && !modId.equals("minecraft")) {
//				too long
//				var info = ModList.get().getModFileById(modId);
//				var author = info != null ? info.getConfig().getConfigElement("authors").orElse(null) : null;
//				if (author == null) {
//					author = info != null ? info.getConfig().getConfigList("mods").get(0).getConfigElement("authors").orElse(null) : null;
//				}
//				modListOpenEnded.add(modId + (author != null ? " by " + author : ""));
                modListOpenEnded.add(modId);
            }
            categoryModMap.get(category).get(modId).putIfAbsent(versionRange, Lists.newArrayList());
            String flag = AnnotationHelper.getValue(ad, "config");
            String description = AnnotationHelper.getValue(ad, "description");
            boolean flagDefault = AnnotationHelper.getValue(ad, "configActivated");
            var featureString = flag.isEmpty() ? "" : " - (default: " + (flagDefault ? "**ON**" : "**OFF**") + ")";
            categoryModMap.get(category).get(modId).get(versionRange)
                    .add(String.format("%s%s", description, featureString));
        });

        var sb = new StringBuilder();
        categoryModMap.forEach((category, modMap) -> {
            var categoryName = StringUtils.capitalize(category);
            if (categoryName.equals("Metrics")) {
                categoryName = "Metrics (Dev Only `-Dalltheleaks.indev=true`)";
            }
            if (categoryName.equals("Feature")) {
                categoryName = "Feature (`config/alltheleaks.json`)";
            }
            sb.append("## ").append(StringUtils.capitalize(categoryName)).append("\n\n");
            modMap.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach((entry) -> {
                sb.append("- ").append(entry.getKey()).append("\n");
                entry.getValue().forEach((versionRange, strings) -> {
                    sb.append("  - ").append(versionRange).append("\n");
                    strings.forEach(s -> sb.append("    - ").append(s).append("\n"));
                });
            });
        });

        AllTheLeaks.LOGGER.info("Mod list open ended: {}", modListOpenEnded);

        try (var writer = Files.newBufferedWriter(FMLPaths.GAMEDIR.get().resolve("issues.md"),
                StandardCharsets.UTF_8)) {
            writer.write(sb.toString());
        } catch (IOException e) {
            AllTheLeaks.LOGGER.error("Failed to write issues.md", e);
        }
    }
}
