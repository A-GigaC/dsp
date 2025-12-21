package nsu.ru;

import nsu.ru.linkedList.LinkedList;
import nsu.ru.worker.Worker;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final long STEP_DELAY_MS = 1000;
    private static final long PASS_DELAY_MS = 1000;

    public static void main(String[] args) {
        LinkedList linkedList = new LinkedList();

        for (int i = 0; i < Integer.parseInt(args[0]); i++) {
            Worker worker = new Worker(linkedList, STEP_DELAY_MS, PASS_DELAY_MS);
            worker.start();
        }

        Scanner sc = new Scanner(System.in);
        while (true) {
            String line = sc.nextLine();

            if (line.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (String c : linkedList) {
                    sb.append(c);
                    sb.append("\n");
                }
                System.out.println("content:");
                System.out.println(sb);
                continue;
            }

            linkedList.addFirst(line);

        }
    }
}