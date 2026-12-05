class Dog:
    def __init__(self, name, age):
        self.name = name
        self.age = age

    def bark(self):
        print(f"{self.name}: Woof!")

if __name__ == "__main__":
    max = Dog("Max", 12)
    max.bark()