package org.example;

import org.example.config.CSVUtil;
import org.example.config.DBUtil;
import org.example.config.DataFetch;
import org.example.config.JSONUtil;
import org.example.dao.ProjectScopeDao;
import org.example.model.ProjectScope;
import org.example.service.impl.ProjectScopeServiceImpl;

import java.io.File;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Hello world!
 *
 */
public class App 
{
    private static final ProjectScopeServiceImpl service= new ProjectScopeServiceImpl();
    public static void main( String[] args ) throws SQLException {
        System.out.println( "Hello World!" );
        System.out.println(DBUtil.getConnection());

        ProjectScopeDao.createTableIfNotExists();

        Scanner sc = new Scanner(System.in);

        while (true){
            printMenu();
            System.out.print("Choose option: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice){
                    case "1":
                        ProjectScope projectScope = DataFetch.promptProject(sc,null);
                        int id=service.addProject(projectScope);
                        break;
                    case "2":
                        List<ProjectScope> all = service.getAllProjects();
                        all.forEach(System.out::println);
                        break;

                    case "3":
                        System.out.print("Enter Project ID: ");
                        Long sid = Long.parseLong(sc.nextLine().trim());
                        ProjectScope found = service.searchProjectById(sid);
                        System.out.println(found == null ? "Not found." : found);
                        break;

                    case "4":
                        System.out.print("Enter Trainer Name: ");
                        String tname = sc.nextLine().trim();
                        List<ProjectScope> byTrainer = service.searchProjectByTrainerName(tname);
                        if (byTrainer.isEmpty()) System.out.println("No projects for trainer.");
                        else byTrainer.forEach(System.out::println);
                        break;

                    case "5":
                        System.out.print("Enter Project ID to update: ");
                        Long uid = Long.parseLong(sc.nextLine().trim());
                        ProjectScope existing = service.searchProjectById(uid);
                        if (existing == null) { System.out.println("Project not found."); break; }
                        ProjectScope upd = DataFetch.promptProject(sc, uid);
                        boolean updated = service.updateProject(upd);
                        System.out.println(updated ? "Updated." : "Update failed.");
                        break;

                    case "6":
                        System.out.print("Enter Project ID to delete: ");
                        Long did = Long.parseLong(sc.nextLine().trim());
                        boolean deleted = service.deleteProject(did);
                        System.out.println(deleted ? "Deleted." : "Delete failed.");
                        break;

                    case "7":
                        System.out.println("Sort By: 1) Title  2) Date  3) Status");
                        String sopt = sc.nextLine().trim();
                        List<ProjectScope> sorted;
//                        if ("1".equals(sopt)) sorted = service.sortByTitle();
//                        else if ("2".equals(sopt)) sorted = service.sortByStartDate();
//                        else sorted = service.sortByStatus();
//                        sorted.forEach(System.out::println);
                        break;
                    case "8":
                        System.out.println("Export format: 1) CSV  2) JSON");
                        String eopt = sc.nextLine().trim();
                        System.out.print("Output file path: ");
                        File of = new File(sc.nextLine().trim());
                        List<ProjectScope> data = service.getAllProjects();
                        if ("1".equals(eopt)) CSVUtil.exportToCSV(data, of);
                        else JSONUtil.exportToJSON(data, of);
                        System.out.println("Exported to " + of.getAbsolutePath());
                        break;

                    case "9":
                        System.out.println("Import format: 1) CSV  2) JSON");
                        String iopt = sc.nextLine().trim();
                        System.out.print("Input file path: ");
                        File inf = new File(sc.nextLine().trim());
                        List<ProjectScope> inData = "1".equals(iopt)
                                ? CSVUtil.importFromCSV(inf)
                                : JSONUtil.importFromJSON(inf);
                        int count = 0;
                        for (ProjectScope ip : inData) {
                            try {
                                service.addProject(ip);
                                count++;
                            } catch (Exception ex) {
                                System.out.println("Skipped: " + ip.getProjectTitle() + " -> " + ex.getMessage());
                            }
                        }
                        System.out.println("Imported " + count + " projects.");
                        break;

                    case "10":
                        System.out.println("Bye!");
                        return;

                    default:
                        System.out.println("Invalid option. Try again.");
                }
            }
            catch (Exception ex){
                System.out.println("Error: " + ex.getMessage());
            }
            System.out.println();

        }
    }

    private static void printMenu() {
        System.out.println("=== Project Scope Management System (PSMS) ===");
        System.out.println("1. Add Project Scope");
        System.out.println("2. View All Projects");
        System.out.println("3. Search Project by ID");
        System.out.println("4. Search Project by Trainer Name");
        System.out.println("5. Update Project");
        System.out.println("6. Delete Project");
        System.out.println("7. Sort Projects (By Title / Date / Status)");
        System.out.println("8. Export All Projects to File (CSV or JSON)");
        System.out.println("9. Import Projects from File");
        System.out.println("10. Exit");
    }
}
