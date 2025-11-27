package org.example.config;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.example.model.ProjectScope;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.Arrays;
import java.util.List;

public class JSONUtil {
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(java.time.LocalDate.class, new LocalDateAdapter())
            .create();

    public static void exportToJSON(List<ProjectScope> list, File file) throws Exception {
        try (FileWriter fw = new FileWriter(file)) {
            gson.toJson(list, fw);
        }
    }

    public static List<ProjectScope> importFromJSON(File file) throws Exception {
        try (FileReader fr = new FileReader(file)) {
            ProjectScope[] arr = gson.fromJson(fr, ProjectScope[].class);
            return Arrays.asList(arr);
        }
    }
}
