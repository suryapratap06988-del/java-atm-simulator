import java.util.*;

class ATMSimulator {

    // MAIN FUNCTION

    public static void main(String a[]) {
        Scanner sc = new Scanner(System.in);

        int personalBalance = 100000;
        int friendBalance = 100000;

        int pin = 1111;

        String history[] = new String[100];
        int denominations[] = { 50, 100, 200, 500, 1000, 5000 };

        int transactionCount = 0;

        while (authenticateUser(pin, sc)) {

            int totalWithdrawn = 0;
            int menuChoice = 0;
            while (menuChoice != 6 && menuChoice != 7) {

                System.out.println("**Please select a service**");
                System.out.println("1. Withdraw");
                System.out.println("2. Deposit");
                System.out.println("3. Transfer");
                System.out.println("4. Balance enquiry");
                System.out.println("5. Change pin");
                System.out.println("6. Exit");
                System.out.println("7. Logout");
                System.out.println("8. Transaction History");

                menuChoice = readInt(sc);

                switch (menuChoice) {

                    case 1:

                        for (int i = 0; i < denominations.length; i++) {
                            System.out.println((i + 1) + ". " + denominations[i]);
                        }

                        System.out.println("Select denomination");
                        int choice = readInt(sc);

                        if (choice < 1 || choice > denominations.length) {
                            System.out.println("Invalid choice");
                            break;
                        }

                        System.out.println("Enter quantity");
                        int quantity = readInt(sc);

                        long amount = (long) denominations[choice - 1] * quantity;
                        if (amount < Integer.MIN_VALUE || amount > Integer.MAX_VALUE) {
                            System.out.println("Invalid amount");
                            break;
                        }
                        int[] withdrawalResult = withdrawMoney(personalBalance, (int) amount, history, transactionCount,
                                totalWithdrawn);

                        personalBalance = withdrawalResult[0];
                        transactionCount = withdrawalResult[1];
                        totalWithdrawn = withdrawalResult[2];

                        break;

                    case 2:
                        System.out.println("Enter amount to deposit: ");
                        int depositAmount = readInt(sc);
                        int depositResult[] = depositMoney(personalBalance, depositAmount, history,
                                transactionCount);
                        personalBalance = depositResult[0];
                        transactionCount = depositResult[1];

                        break;

                    case 3:

                        System.out.println("Enter amount to transfer: ");
                        int transfer = readInt(sc);

                        int[] transferResult = transferMoney(personalBalance, transfer, friendBalance, history,
                                transactionCount);
                        personalBalance = transferResult[0];
                        friendBalance = transferResult[1];
                        transactionCount = transferResult[2];
                        break;

                    case 4:
                        System.out.println("enter account name");
                        String name = sc.next();
                        checkBalance(personalBalance, friendBalance, name);
                        break;

                    case 5:
                        System.out.println("enter new pin");
                        int newPin = readInt(sc);
                        pin = changePin(pin, newPin);
                        break;

                    case 6:
                        System.out.println("Thank you for using our ATM");
                        break;

                    case 7:
                        System.out.println("Logged out successfully");
                        break;

                    case 8:
                        displayTransactionHistory(history, transactionCount);
                        break;

                    default:
                        System.out.println("Invalid choice");
                }
            }
            if (menuChoice == 6) {
                break;
            }

        }
        sc.close();
    }

    // WITHDRAW FUNCTION

    public static int[] withdrawMoney(int personal, int withdraw, String history[], int count, int totalWithdrawn) {
        if (withdraw > 10000 - totalWithdrawn) {
            System.out.println("Can't withdraw money session limit reached");
        } else {
            if (withdraw <= 0) {
                System.out.println("Invalid amount");
            } else if (withdraw > 5000) {
                System.out.println("can't withdraw more than 5000");
            } else if (personal < withdraw) {
                System.out.println("Insufficient balance");
            } else {
                personal = personal - withdraw;
                totalWithdrawn += withdraw;

                count = addTransaction(history, count, "Withdrawn: $" + withdraw);
                System.out.println("Transaction complete");
            }
        }
        return new int[] { personal, count, totalWithdrawn };
    }

    // DEPOSIT FUNCTION

    public static int[] depositMoney(int personal, int depositAmount, String history[], int count) {

        if (depositAmount <= 0) {
            System.out.println("Invalid amount");
        } 
        else if (depositAmount > Integer.MAX_VALUE - personal)
        {
            System.out.println("Balance limit exceeded");
        }
        else {
            personal = personal + depositAmount;
            count = addTransaction(history, count, "Deposited: $" + depositAmount);
            System.out.println("Transaction complete");
        }
        return new int[] { personal, count };
    }

    // TRANSFER FUNCTION

    public static int[] transferMoney(int personal, int transfer, int friend, String history[], int count) {

        if (transfer <= 0) {
            System.out.println("Invalid amount");
        } else if (transfer > 5000) {
            System.out.println("Can't transfer more than  5000 ");
        } 
        else if (personal < transfer) {
            System.out.println("Insufficient balance");
        } 
        else if (transfer > Integer.MAX_VALUE - friend)
        {
            System.out.println("Balance limit exceeded");
        }
        else {
            personal = personal - transfer;
            friend = friend + transfer;
            count = addTransaction(history, count, "Transferred: $" + transfer);
            System.out.println("Transaction complete");
        }
        return new int[] { personal, friend, count };
    }

    // BALANCE ENQUIRY

    public static void checkBalance(int personal, int friend, String name) {
        if (name.equals("personal")) {
            System.out.println(personal);
        } else if (name.equals("friend")) {
            System.out.println(friend);
        } else {
            System.out.println("Invalid name entered");
        }
    }

    // PIN CHANGING

    public static int changePin(int old, int current) {
        if (current == old) {
            System.out.println("Can't use the same pin");
            return old;
        } else if (current >= 1000 && current <= 9999) {
            System.out.println("PIN changed successfully");
            return current;
        } else {
            System.out.println("Invalid pin entered");
            return old;
        }
    }

    // TRANSACTION HISTORY

    public static void displayTransactionHistory(String history[], int count) {
        System.out.println("------------------------\n   TRANSACTION HISTORY\n------------------------");
        if (count == 0) {
            System.out.println("History empty");
        } else {
            for (int i = 0; i < count; i++) {
                System.out.println(history[i]);
            }
        }
    }

    // PIN AUTHENTICATION

    public static boolean authenticateUser(int pin, Scanner sc) {
        int failedAttempts = 0;
        while (failedAttempts < 3) {
            System.out.println("Enter you 4 digit pin");
            if(!sc.hasNextInt())
            {
                sc.next();
                failedAttempts++;
                System.out.println("incorrect pin");
                System.out.println("Attempts remaining : " + (3 - failedAttempts));
                continue;
            }
            int enteredPin = sc.nextInt();

            if (enteredPin == pin) {
                return true;
            } 
            failedAttempts++;
            System.out.println("incorrect pin");
            System.out.println("Attempts remaining : " + (3 - failedAttempts));
            
        }
        System.out.println("Attempts exhausted");
        return false;
    }

    //VALIDATION OF INPUT

    public static int readInt(Scanner sc)
    {
        while(!sc.hasNextInt())
        {
            System.out.println("Invalid input. Enter an integer");
            sc.next();
        }
        return sc.nextInt();
    }

    //ADD TRANSACTION

    public static int addTransaction(String[] history,int count, String record)
    {
        if(count < history.length)
        {
            history[count] = record;
            count++;
        }
        else{
            for(int i = 0 ; i<history.length-1 ; i++)
            {
                history[i] = history[i+1];
            }
            history[history.length - 1] = record;
        }
        return count;
    }
}