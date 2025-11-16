import java.io.*;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String AllFile = "C:\\Users\\d5ysu\\Documents\\Lab\\AllFile.txt";
    private static final String Music1 = "https://rus.hitmotop.com/get/music/20190823/Maks_Korzh_-_2_tipa_lyudejj_66225125.mp3";
    private static final String Music2 = "https://rus.hitmotop.com/get/music/20250802/Vanya_Dmitrienko_-_SHjolk_79362904.mp3";
    private static final String Foto1 = "https://i.pinimg.com/736x/14/6f/c6/146fc665756bce8b6d8cc4f7ad6dc0b7.jpg";
    private static final String Foto2 = "https://i.pinimg.com/originals/fa/3f/44/fa3f444e6bc61f66a9c7d62c916d1c8d.jpg";
    private static final String PathFile = "all/";
    private static final ProcessHandle currentProcess = ProcessHandle.current();
    private static final List<Integer> process = new ArrayList<>();
    private static Process Process1 = null;
    private static Process Process2 = null;
    private static Process Process3 = null;
    private static Process Process4 = null;

    public static void main(String[] args) throws IOException {
        System.out.println("Скачивание файлов ");
        System.out.println("1. Скачать все файлы");
        System.out.println("2. Скачать первую песню");
        System.out.println("3. Скачать вторую песню");
        System.out.println("4. Скачать первое фото");
        System.out.println("5. Скачать второе фото");

        Scanner scanner = new Scanner(System.in);
        int input = scanner.nextInt();
        new File(PathFile).mkdirs(); // Исправлено на mkdirs()

        if (input == 1) {
            downloading(AllFile, PathFile);
        } else if (input == 2) {
            downloadingOne(Music1, PathFile + "music1.mp3");
            Process1 = open(PathFile + "music1.mp3", "Первая песня");
        } else if (input == 3) {
            downloadingOne(Music2, PathFile + "music2.mp3");
            Process2 = open(PathFile + "music2.mp3", "Вторая песня"); // Исправлена опечатка
        } else if (input == 4) {
            downloadingOne(Foto1, PathFile + "foto1.jpg");
            Process3 = open(PathFile + "foto1.jpg", "Первое фото");
        } else if (input == 5) {
            downloadingOne(Foto2, PathFile + "foto2.jpg"); // Исправлено имя файла
            Process4 = open(PathFile + "foto2.jpg", "Второе фото"); // Исправлено имя файла
        }
        showProcessInfo();
        scanner.close(); // Добавлено закрытие Scanner
    }

    static void downloading(String way, String PathFile) {
        // Создаем файл со списком URL если он не существует
        createFileIfNotExists();

        try (BufferedReader fileReader = new BufferedReader(new FileReader(way))) {
            String url;
            int count = 0;
            while ((url = fileReader.readLine()) != null) {
                if (!url.trim().isEmpty()) {
                    try {
                        String fileName;
                        if (count == 0 || count == 1) { // Исправлено: индексы начинаются с 0
                            fileName = PathFile + "file" + count + ".mp3";
                        } else {
                            fileName = PathFile + "file" + count + ".jpg";
                        }
                        downloadUsingNIO(url, fileName); // Исправлено имя метода
                        System.out.println("Успешно скачано: " + fileName);
                        count++;
                    } catch (IOException e) {
                        System.out.println("Ошибка загрузки: " + url);
                    }
                }
            }
            System.out.println("Всего скачано файлов: " + count);
        } catch (IOException e) {
            System.out.println("Ошибка при чтении файла " + e.getMessage());
        }
    }

    static void downloadingOne(String way, String PathFile) {
        try {
            downloadUsingNIO(way, PathFile); // Исправлено имя метода
            System.out.println("Файл успешно скачан: " + PathFile); // Исправлена опечатка
        } catch (IOException e) {
            System.out.println("Ошибка при загрузке файла: " + e.getMessage());
        }
    }

    private static void downloadUsingNIO(String strUrl, String file) throws IOException { // Исправлено имя метода
        URL url = new URL(strUrl);
        try (ReadableByteChannel byteChannel = Channels.newChannel(url.openStream());
             FileOutputStream stream = new FileOutputStream(file)) {
            stream.getChannel().transferFrom(byteChannel, 0, Long.MAX_VALUE);
        }
    }

    private static Process open(String FilePath, String Name) throws IOException {
        File file = new File(FilePath);
        if (file.exists()) {
            ProcessBuilder pb = new ProcessBuilder();
            // Исправлена команда - добавлен пробел после start
            pb.command("cmd.exe", "/c", "start", "\"\"", FilePath);
            System.out.println("Открыт файл: " + Name);
            return pb.start();
        } else {
            System.out.println("Файл не найден: " + FilePath);
            return null;
        }
    }

    private static void showProcessInfo() {
        System.out.println("Информация о текущих процессах:");

        if (Process1 != null && Process1.isAlive()) {
            System.out.println("Процесс 1 - Первая песня");
            System.out.println("PID: " + Process1.pid());
            process.add((int) Process1.pid());
            System.out.println("Активен: " + Process1.isAlive());
        }
        if (Process2 != null && Process2.isAlive()) {
            System.out.println("Процесс 2 - Вторая песня");
            System.out.println("PID: " + Process2.pid());
            process.add((int) Process2.pid());
            System.out.println("Активен: " + Process2.isAlive());
        }
        if (Process3 != null && Process3.isAlive()) {
            System.out.println("Процесс 3 - Первое фото");
            System.out.println("PID: " + Process3.pid());
            process.add((int) Process3.pid());
            System.out.println("Активен: " + Process3.isAlive());
        }
        if (Process4 != null && Process4.isAlive()) {
            System.out.println("Процесс 4 - Второе фото");
            System.out.println("PID: " + Process4.pid());
            process.add((int) Process4.pid());
            System.out.println("Активен: " + Process4.isAlive());
        }
        System.out.println("Текущий PID: " + currentProcess.pid());
        System.out.println("Активен: " + currentProcess.isAlive());
        System.out.println("Дочерние процессы: " + currentProcess.children().count());
        System.out.println("Информация: " + currentProcess.info());
        System.out.println("Список PID процессов: " + process);
    }

    // Метод для создания файла со списком URL если он не существует
    private static void createFileIfNotExists() {
        File file = new File(AllFile);
        if (!file.exists()) {
            try {
                file.getParentFile().mkdirs();
                try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                    writer.println(Music1);
                    writer.println(Music2);
                    writer.println(Foto1);
                    writer.println(Foto2);
                    System.out.println("Создан файл со списком URL: " + AllFile);
                }
            } catch (IOException e) {
                System.err.println("Ошибка создания файла: " + e.getMessage());
            }
        }
    }
}