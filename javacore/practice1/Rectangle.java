package practice1;

public class Rectangle extends Shape {
    public Rectangle() { super(); }
    public Rectangle(double width, double height) { super(width, height); }

    public double getArea() { return width * height; }
    public double getPerimeter() { return 2 * (width + height); }

    @Override
    public void displayInfo() {
        System.out.println("Rectangle [Width: " + width + ", Height: " + height
                + ", Area: " + getArea() + ", Perimeter: " + getPerimeter() + "]");
    }
}