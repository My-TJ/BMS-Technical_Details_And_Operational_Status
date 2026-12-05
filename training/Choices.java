public class Choices{
    public static void main(String[] args){
        int age = 1002;
        switch (age){
            case 1:
                System.out.println("You're very young!");
                break; //Always include the break for every case
            case 21:
                System.out.println("We have same age");
                break;
            default:
                System.out.println("Thanks for your age");
                break;     
        }
    }
}