package org.example.config;



import org.example.model.ProjectScope;

import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class CSVUtil {
    private static final String DELIM = "|"; // for lists
    private static final String SEP = ",";    // CSV separator
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static void exportToCSV(List<ProjectScope> list, File file) throws Exception {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("projectId,projectTitle,trainerName,technologies,startDate,endDate,deliveryMode,participantsCount,trainingStatus,deliverables,milestones,risks,remarks");
            for (ProjectScope p : list) {
                pw.printf("%d,%s,%s,%s,%s,%s,%s,%d,%s,%s,%s,%s,%s%n",
                        p.getProjectId(),
                        esc(p.getProjectTitle()),
                        esc(p.getTrainerName()),
                        esc(String.join(DELIM, p.getTechnologies())),
                        p.getStartDate().format(FMT),
                        p.getEndDate().format(FMT),
                        p.getDeliveryMode(),
                        p.getParticipantCount(),
                        p.getTrainingStatus().name(),
                        esc(String.join(DELIM, p.getDeliverables())),
                        esc(String.join(DELIM, p.getMilestones())),
                        esc(p.getRisks() == null ? "" : String.join(DELIM, p.getRisks())),
                        esc(p.getRemarks() == null ? "" : p.getRemarks()));
            }
        }
    }

    public static List<ProjectScope> importFromCSV(File file) throws Exception {
        List<ProjectScope> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String header = br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                String[] a = splitCSV(line);
                if (a.length < 13) continue;
                ProjectScope p = DataFetch.fromFields(
                        a[1], a[2],              
                        Arrays.asList(a[3].split("\\|")), 
                        a[4], a[5],              
                        a[6],                    
                        Integer.parseInt(a[7]), 
                        a[8],                    
                        Arrays.asList(a[9].split("\\|")), 
                        Arrays.asList(a[10].split("\\|")),
                        a[11],
                        a[12]                    
                );
                list.add(p);
            }
        }
        return list;
    }

    private static String esc(String s) {
        if (s == null) return "";
        String t = s.replace("\"", "\"\"");
        if (t.contains(",") || t.contains("\"") || t.contains("\n")) {
            return "\"" + t + "\"";
        }
        return t;
    }

    private static String[] splitCSV(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i=0;i<line.length();i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c=='"') {
                    if (i+1<line.length() && line.charAt(i+1)=='"') {
                        cur.append('"'); i++;
                    } else {
                        inQuotes=false;
                    }
                } else cur.append(c);
            } else {
                if (c=='"') inQuotes=true;
                else if (c==',') { out.add(cur.toString()); cur.setLength(0); }
                else cur.append(c);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
}

