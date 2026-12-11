import cli.CommandHandler;
import java.util.Scanner;

public class Main{

    public static void main(String[] args){
        CommandHandler handler=new CommandHandler();
        Scanner scanner=new Scanner(System.in);

        System.out.println("Campus Logistics Engine. Type HELP for commands.");

        while(scanner.hasNextLine()){
            String line=scanner.nextLine();
            if(line.trim().equalsIgnoreCase("EXIT")){
                break;
            }
            String result=handler.execute(line);
            if(!result.isEmpty()){
                System.out.println(result);
            }
        }
        scanner.close();
    }
}