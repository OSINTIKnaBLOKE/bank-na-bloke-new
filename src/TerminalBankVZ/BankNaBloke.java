package TerminalBankVZ;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

public class BankNaBloke {

    private static final String NAME_COMPANY = "NA BLOKE";
    private static double MY_BALANCE = 1000.0;
    private static Scanner SCANNER = new Scanner(System.in);
    public static HashMap<String, BankAccount> userBank = new HashMap<>();

    static void main() throws InsufficientFindException, IOException, NotUsersException {

        loadDatabase(userBank);

        boolean isActive = true;
        System.out.println("Добро пожаловать в банк " + NAME_COMPANY);
        register(userBank);


        String menu = """
                        1. Пополнить баланс              6. Показать баланс пользователя
                        2. Снять наличные                7. Заблокировать пользователя
                        3. Показать историю операций     8. Перевести деньги другому пользователю    0 - купить подписку
                        4. Показать баланс               9. Выход
                        5. Показать пользователей        10. Перевод между пользователями          
                """;

        while (isActive) {

            LocalDateTime time = LocalDateTime.now();
            IO.println(" ");
            IO.println("                               === " + NAME_COMPANY + " ===");
            IO.println(menu);
            IO.print("Выберите действие (введите цифру действия): ");
            int inputMenu = SCANNER.nextInt();
            SCANNER.nextLine();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm.ss");

            switch (inputMenu) {
                // купить подписку 0
                case 0:
                    buyPremium(userBank);
                    break;
                // 1. Пополнить баланс (себе)
                case 1:
                    depositAmount(time);
                    break;
                // 2. Снять наличные
                case 2:
                    anAmountMoney(time);
                    break;
                // 3. Показать историю операций
                case 3:
                    forOperation();
                    break;
                // 4. Показать баланс
                case 4:
                    System.out.println(getMyBalance());
                    break;
                // 5. Показать пользователей
                case 5:
                    databaseUser();
                    break;
                // 6. Показать баланс пользователей
                case 6:
                    userBankBalance(userBank);
                    break;
                // 7. Заблокировать пользователя
                case 7:
                    System.out.println(banUserMode(userBank));
                    break;
                // 8. Перевести деньги другому пользователю
                case 8:
                    System.out.println(transactionMeAndUser(userBank, time));
                    break;
                // 9. Выход
                case 9:
                    System.err.println("Выход из системы...");
                    saveDatabase(userBank, time);
                    isActive = false;
                    break;
                case 10:
                    transactionUserForUser(userBank);
                    break;
                default:
                    System.err.println("Неизвестная операция " + TransactionStatusVZ.STATUS_ERROR);
            }
        }

    }

    private static double getMyBalance() {
        return MY_BALANCE;
    }

    private static void buyPremium(HashMap<String, BankAccount> userBank) throws InsufficientFindException {
        System.out.println("Кто покупает подписку: ");
        String input = SCANNER.nextLine();

        if (userBank.containsKey(input)) {
            BankAccount account = userBank.get(input);
            account.buyPremium();
            String text = "Пользователь: " + input + " купил подписку";
            saveDateTimeTransaction(text);
        }
    }

    // переделать переводы (потом)

    /**
     * @return нечего
     * @throws IOException       исключение при вызове loadDatabase
     * @throws NotUsersException если пользователь не найден или не существует
     *
     */

    private static void transactionUserForUser(HashMap<String, BankAccount> userBank) throws IOException, NotUsersException {
        loadDatabase(userBank);
        IO.println("Кто переводит?");
        String inputUser = SCANNER.nextLine();
        IO.println("Кому?");
        String inputUser1 = SCANNER.nextLine();

        if (userBank.containsKey(inputUser)) {
            if (userBank.containsKey(inputUser1)) {

                BankAccount user = userBank.get(inputUser);
                BankAccount user1 = userBank.get(inputUser1);

                try {
                    fundsTransfer(user, user1);
                } catch (InsufficientFindException e) {
                    System.out.println(e.getMessage());
                }
            } else {
                throw new NotUsersException("Пользователь отсутствует!");
            }
        } else {
            throw new NotUsersException("Пользователь отсутствует!");
        }
    }

    /**
     * Метод для регистрации нового пользователя
     *
     * @return добавляет пользователя в БД
     * @throws NotUsersException Если пользователь ввел пустое имя или совпадение по имени
     *
     */

    private static void register(HashMap<String, BankAccount> userBank) throws NotUsersException {
        IO.println("Введите ваше имя для регистрации: ");
        String accOwner = SCANNER.nextLine();

        if (accOwner.trim().isEmpty()) {
            throw new NotUsersException("Ошибка! Имя не может быть пустым!");
        }

        if (userBank.containsKey(accOwner)) {
            IO.println("Добрый день! " + accOwner);
            return;
        }

        BankAccount newUserBank = new BankAccount(accOwner, MY_BALANCE, true);
        userBank.put(accOwner, newUserBank);
        IO.println("Пользователь " + accOwner + " Успешно зарегистрирован!");
        IO.println(TransactionStatusVZ.STATUS_SUCCESSFULLY);
    }

    /**
     * Метод для перевода с личного счета на счет получателя
     *
     * @return Возращает статус переведа
     * @throws IOException               исключение при вызове метода loadDatabase
     * @throws NotUsersException         исключение при отсутствии пользователя
     * @throws InsufficientFindException недостаточно средств или неверная сумма
     *
     */

    private static TransactionStatusVZ transactionMeAndUser(HashMap<String, BankAccount> userBank,
                                                            LocalDateTime localDateTime)
            throws IOException,
            NotUsersException,
            InsufficientFindException {
        loadDatabase(userBank);
        IO.print("Кому перевести деньги? : ");
        String userNameTransaction = SCANNER.nextLine();

        if (userBank.containsKey(userNameTransaction)) {
            IO.print("Сколько перевести? : ");
            double transaction = SCANNER.nextDouble();
            SCANNER.nextLine();

            if (transaction <= MY_BALANCE) {
                MY_BALANCE -= transaction;
                BankAccount currentRecipientBalance = userBank.get(userNameTransaction);
                currentRecipientBalance.addMoney(transaction);
                userBank.put(userNameTransaction, currentRecipientBalance);
                String text = "Вы переводите сумму: " + transaction + " ользователю " + userNameTransaction;
                saveDateTimeTransaction(text);
            } else {
                throw new InsufficientFindException("Недостаточно средст");
            }
        }
        throw new NotUsersException("Пользователь не найден!");
    }

    // 3. Показать историю операций
    private static void forOperation() {
        IO.println("Список всех операций");
        Path path = Path.of("src/TerminalBankVZ/TimeTransaction.txt");

        try {
            List<String> operation = Files.readAllLines(path);
            for (String line : operation) {
                // пропускаем пустые строки
                if (line.trim().isEmpty()) {
                    continue;
                }

                IO.println(line);
            }
        } catch (IOException e){
            e.printStackTrace();
        }
    }

    // 2. снять наличные
    private static void anAmountMoney(LocalDateTime localDateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss");
        String text = localDateTime.format(formatter);
        IO.println("Сколько снять?: ");
        double anAmountMoney = SCANNER.nextDouble();
        SCANNER.nextLine();
        IO.println("Деньги сняли " + anAmountTransaction(anAmountMoney, true) + " " + text);

        String text1 = "" + anAmountMoney;
        saveDateTimeTransaction(text1);
    }

    // 6. Показать баланс пользователей
    private static void userBankBalance(HashMap<String, BankAccount> userBank) {
        for (var ent : userBank.entrySet()) {
            IO.println(ent.getKey() + " " + ent.getValue().getBalance());
        }
    }

    // 1. Пополнить баланс
    private static void depositAmount(LocalDateTime localDateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss");
        String text = localDateTime.format(formatter);
        IO.print("Пополнить баланс на ");
        double depositAmount = SCANNER.nextDouble();
        SCANNER.nextLine();
        IO.println("Деньги усмешно зачислены: " + depStatusVZ(depositAmount, true) + " " + text);

        String text1 = "" + depositAmount;
        saveDateTimeTransaction(text1);
    }

    // Проверкка на снятие
    // доп ко 2
    private static TransactionStatusVZ anAmountTransaction(double anAmountMoney,
                                                           boolean isPremium) {
        if (isPremium) {
            if (anAmountMoney > MY_BALANCE) {
                return TransactionStatusVZ.INSUFFICIENT_FIND;
            }
            if (anAmountMoney >= 100_000) {
                return TransactionStatusVZ.LIMIT_EXCEEDED;
            }

            MY_BALANCE -= anAmountMoney;
            String text = "-" + anAmountMoney;
            saveDateTimeTransaction(text);
            return TransactionStatusVZ.STATUS_SUCCESSFULLY;
        } else {
            if (anAmountMoney > MY_BALANCE) {
                return TransactionStatusVZ.INSUFFICIENT_FIND;
            }
            if (anAmountMoney >= 50_000) {
                return TransactionStatusVZ.LIMIT_EXCEEDED;
            }
            MY_BALANCE -= anAmountMoney;
            String text = "-" + anAmountMoney;
            saveDateTimeTransaction(text);
        }
        return TransactionStatusVZ.STATUS_SUCCESSFULLY;
    }

    // доп к 1-ому
    private static TransactionStatusVZ depStatusVZ(double depAmount,
                                                   boolean isPremium) {
        if (isPremium) {
            if (depAmount < 0) {
                return TransactionStatusVZ.INVALID_AMOUNT;
            }
            if (depAmount >= 100_000) {
                return TransactionStatusVZ.INVALID_AMOUNT;
            }

            MY_BALANCE += depAmount;
            String text = "" + depAmount;
            saveDateTimeTransaction(text);
        } else {
            if (depAmount < 0) {
                return TransactionStatusVZ.INVALID_AMOUNT;
            }
            if (depAmount >= 50_000) {
                return TransactionStatusVZ.INVALID_AMOUNT;
            }
            MY_BALANCE += depAmount;
            String text = "" + depAmount;
            saveDateTimeTransaction(text);
        }
        return TransactionStatusVZ.STATUS_SUCCESSFULLY;
    }

    // 7. Заблокировать пользователя
    private static TransactionStatusVZ banUserMode(HashMap<String, BankAccount> userBank) {
        System.out.print("Заблокировать пользователя: ");
        String bannedUserBank = SCANNER.nextLine();
        // Если пользователь найдем убераем его из списка
        // Иначе просто отсутствие пользователя
        if (userBank.containsKey(bannedUserBank)) {
            userBank.remove(bannedUserBank);
            return TransactionStatusVZ.STATUS_SUCCESSFULLY;
        }
        return TransactionStatusVZ.STATUS_USER_ABSENCE;
    }


    private static void fundsTransfer(BankAccount user,
                                      BankAccount user1) throws InsufficientFindException {

        System.out.println("Пользователь " + user.getAccountOwner() + " Переводит деньги " + user1.getAccountOwner());
        System.out.print("Сумма: ");
        double deposit = SCANNER.nextDouble();

        if (deposit > 0 && deposit <= 50_000 && user.isPremiumActive()) {
            if (user.getBalance() > 0 && deposit <= user.getBalance()) {
                user.subtractMoney(deposit);
                user1.addMoney(deposit);

                System.out.println(TransactionStatusVZ.STATUS_SUCCESSFULLY);
            } else {
                throw new InsufficientFindException("недостаточно средст!");
            }
        } else {
            System.out.println(TransactionStatusVZ.INVALID_AMOUNT);
        }
        String timeTransaction = "Пользователь " + user.getAccountOwner() + " Переводит деньги " + user1.getAccountOwner();
        saveDateTimeTransaction(timeTransaction);
    }

    protected static void saveDatabase(HashMap<String, BankAccount> userBank, LocalDateTime localDateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss");
        Path path = Path.of("src/TerminalBankVZ/bankDatabase.txt");
        StringBuilder sb = new StringBuilder();

        String text = localDateTime.format(formatter);

        for (BankAccount account : userBank.values()) {
            sb.append(account.getAccountOwner())
                    .append(";")
                    .append(account.getBalance())
                    .append(";")
                    .append(account.getSubscriptionEndData() == null ? "false" : account.getSubscriptionEndData())
                    .append(";")
                    .append(text)
                    .append("\n");
        }

        try {
            Files.writeString(path, sb.toString());
            System.out.println("База данных успешно сохранена в файл!");
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении базы: " + e.getMessage());
        }
    }

    private static void loadDatabase(HashMap<String, BankAccount> userBank) {
        Path path = Path.of("src/TerminalBankVZ/bankDatabase.txt");

        if (!Files.exists(path)) {
            System.err.println("Файл базы данных не найден \n");
            System.err.println("Был создан новый файл");
            return;
        }

        try {
            List<String> list = Files.readAllLines(path);

            for (String line : list) {
                // пропускаем пустые строки
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(";");
                String name = data[0];
                double balance = Double.parseDouble(data[1]);
                boolean isPrime = Boolean.parseBoolean(data[2]);

                userBank.put(name, new BankAccount(name, balance, isPrime));
            }

        } catch (IOException e) {
            System.err.println("Ошибка при загрузке файла " + e.getMessage());
        }
    }

    private static void databaseUser() {
        Path path = Path.of("src/TerminalBankVZ/bankDatabase.txt");

        try {
            List<String> list = Files.readAllLines(path);

            for (String line : list) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] data = line.split(";");
                String name = data[0];
                double balance = Double.parseDouble(data[1]);
                boolean isPrime = Boolean.parseBoolean(data[2]);
                IO.println("Имя " + name + " Баланс " + balance + " статус подписки " + isPrime);
            }
            IO.println("Пользователей в базе " + list.size());
        } catch (Exception e) {
            System.err.println(TransactionStatusVZ.STATUS_ERROR);
        }
    }

    // сейвит время транзакции ()
    static void saveDateTimeTransaction(String text){
        LocalDateTime time = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss");

        text = text + " " + time.format(formatter);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/TerminalBankVZ/TimeTransaction.txt", true))) {
            writer.write(text);
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}