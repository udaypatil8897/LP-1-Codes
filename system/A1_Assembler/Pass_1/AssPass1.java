import java.io.*;
import java.util.*;

public class AssPass1 {
    public static void main(String[] args) {
        try {
            BufferedReader br = new BufferedReader(new FileReader("input.asm"));
            BufferedWriter ic = new BufferedWriter(new FileWriter("ic.txt"));
            BufferedWriter sym = new BufferedWriter(new FileWriter("sym.txt"));
            BufferedWriter lit = new BufferedWriter(new FileWriter("lit.txt"));
            BufferedWriter pool = new BufferedWriter(new FileWriter("pool.txt"));

            Map<String, Integer> symtab = new LinkedHashMap<>();
            List<String> littab = new ArrayList<>();
            List<Integer> pooltab = new ArrayList<>();
            pooltab.add(0);

            int lc = 0;
            String line;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue; // skip empty lines

                String[] parts = line.split("[ ,]+");
                String opcode = parts[0].toUpperCase();

                // START
                if (opcode.equals("START")) {
                    lc = Integer.parseInt(parts[1]);
                    ic.write("(AD,01)\t(C," + lc + ")\n");
                    continue;
                }

                // END
                if (opcode.equals("END")) {
                    ic.write("(AD,02)\n");
                    pooltab.add(littab.size());
                    break;
                }

                // LTORG
                if (opcode.equals("LTORG")) {
                    ic.write("(AD,03)\n");
                    pooltab.add(littab.size());
                    continue;
                }

                // READ
                if (opcode.equals("READ")) {
                    String symb = parts[1];
                    symtab.putIfAbsent(symb, -1);
                    ic.write("(IS,09)\t(S," + new ArrayList<>(symtab.keySet()).indexOf(symb) + ")\n");
                    lc++;
                    continue;
                }

                // PRINT
                if (opcode.equals("PRINT")) {
                    String symb = parts[1];
                    symtab.putIfAbsent(symb, -1);
                    ic.write("(IS,10)\t(S," + new ArrayList<>(symtab.keySet()).indexOf(symb) + ")\n");
                    lc++;
                    continue;
                }

                // STOP
                if (opcode.equals("STOP")) {
                    ic.write("(IS,00)\n");
                    lc++;
                    continue;
                }

                // MOVEM / MOVER / ADD / SUB
                if (opcode.equals("MOVER") || opcode.equals("MOVEM") || opcode.equals("ADD") || opcode.equals("SUB")) {
                    String reg = parts[1].toUpperCase();
                    String mem = parts[2];
                    int regCode = switch (reg) {
                        case "AREG" -> 1;
                        case "BREG" -> 2;
                        case "CREG" -> 3;
                        case "DREG" -> 4;
                        default -> 0;
                    };
                    if (mem.startsWith("='")) {
                        littab.add(mem);
                        ic.write("(IS,0X)\t(R," + regCode + ")\t(L," + (littab.size() - 1) + ")\n");
                    } else {
                        symtab.putIfAbsent(mem, -1);
                        ic.write("(IS,0X)\t(R," + regCode + ")\t(S," + new ArrayList<>(symtab.keySet()).indexOf(mem) + ")\n");
                    }
                    lc++;
                    continue;
                }

                // DS and DC
                if (parts.length >= 3 && (parts[1].equalsIgnoreCase("DS") || parts[1].equalsIgnoreCase("DC"))) {
                    String label = parts[0];
                    symtab.put(label, lc);
                    if (parts[1].equalsIgnoreCase("DS")) {
                        ic.write("(DL,01)\t(C," + parts[2] + ")\n");
                        lc += Integer.parseInt(parts[2]);
                    } else {
                        ic.write("(DL,02)\t(C," + parts[2] + ")\n");
                        lc++;
                    }
                    continue;
                }
            }

            // Write Symbol Table
            sym.write("Symbol\tAddress\n");
            int addr = 0;
            for (String key : symtab.keySet()) {
                if (symtab.get(key) == -1) {
                    symtab.put(key, lc + addr++);
                }
                sym.write(key + "\t" + symtab.get(key) + "\n");
            }

            // Write Literal Table
            lit.write("Literal\tAddress\n");
            addr = lc;
            for (String l : littab) {
                lit.write(l + "\t" + addr++ + "\n");
            }

            // Write Pool Table
            pool.write("# Pool Table #\n");
            for (int p : pooltab) pool.write(p + "\n");

            br.close();
            ic.close();
            sym.close();
            lit.close();
            pool.close();

            System.out.println("\n✅ PASS 1 executed successfully!");
            System.out.println("Generated: ic.txt, sym.txt, lit.txt, pool.txt");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
