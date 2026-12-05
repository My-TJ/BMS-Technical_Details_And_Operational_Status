public class Dog{
    private String name; //hidden from outside code
    private int age;

    // getter: Let other classes READ the value
    public getName(){
        return name
    }
    public getAge(){
        return age
    }

    //setters: Let other classes CHANGE the value with control

    public Dog(String name, int age){
        this.name = name;
        this.age = age;
    } 
    public void bark(){
        System.out.printf("%s: Woof!\n", name);
    }

    public static void main(String[] args){
        Dog max = new Dog("max", 12);
        max.bark();
    }
}

