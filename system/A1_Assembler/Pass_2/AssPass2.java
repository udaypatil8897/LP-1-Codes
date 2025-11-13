import java.io.*;
import java.util.*;

public class AssPass2 {
    public static void main(String[] args) {
        try {
            // Step 1: Load Symbol Table
            Map<Integer, Integer> symtab = new HashMap<>();
            BufferedReader sym = new BufferedReader(new FileReader("sym.txt"));
            String line;
            int index = 0;
            sym.readLine(); // Skip header
            while ((line = sym.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\s+");
                if (parts.length >= 2) {
                    symtab.put(index++, Integer.parseInt(parts[1]));
                }
            }
            sym.close();

            // Step 2: Load Literal Table
            Map<Integer, Integer> littab = new HashMap<>();
            BufferedReader lit = new BufferedReader(new FileReader("lit.txt"));
            index = 0;
            lit.readLine(); // Skip header
            while ((line = lit.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\s+");
                if (parts.length >= 2) {
                    littab.put(index++, Integer.parseInt(parts[1]));
                }
            }
            lit.close();

            // Step 3: Process Intermediate Code
            BufferedReader ic = new BufferedReader(new FileReader("ic.txt"));
            BufferedWriter machine = new BufferedWriter(new FileWriter("machine.txt"));

            System.out.println("\n--- MACHINE CODE OUTPUT ---\n");

            while ((line = ic.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Skip Assembler Directives
                if (line.contains("(AD")) continue;

                // Handle Declarative Statements (DL)
                if (line.contains("(DL")) {
                    if (line.contains("(C,")) {
                        String constant = line.replaceAll(".*\\(C,([0-9]+)\\).*", "$1");
                        String output = "00 0 " + constant;
                        machine.write(output + "\n");
                        System.out.println(output);
                    }
                    continue;
                }

                // Handle Imperative Statements (IS)
                if (line.contains("(IS")) {
                    String opcode = line.replaceAll(".*\\(IS,([0-9A-Z]+)\\).*", "$1");
                    String reg = line.contains("(R,") ? line.replaceAll(".*\\(R,([0-9]+)\\).*", "$1") : "0";
                    String mem = "000";

                    if (line.contains("(S,")) {
                        int symIndex = Integer.parseInt(line.replaceAll(".*\\(S,([0-9]+)\\).*", "$1"));
                        mem = String.valueOf(symtab.getOrDefault(symIndex, 0));
                    } else if (line.contains("(L,")) {
                        int litIndex = Integer.parseInt(line.replaceAll(".*\\(L,([0-9]+)\\).*", "$1"));
                        mem = String.valueOf(littab.getOrDefault(litIndex, 0));
                    }

                    String output = opcode + " " + reg + " " + mem;
                    machine.write(output + "\n");
                    System.out.println(output);
                }
            }

            ic.close();
            machine.close();

            System.out.println("\n✅ PASS 2 executed successfully!");
            System.out.println("Check: machine.txt");

        } catch (Exception e) {
            System.out.println("Error: " + e);
        }
    }
}
