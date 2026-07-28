package practice1;

public class Circle extends Shape {
    public Circle() { super(); }
    public Circle(double radius) { super(radius, radius); }

    public double getRadius() { return width; }
    public void setRadius(double radius) { this.width = radius; this.height = radius; }

    @Override
    public void setWidth(double width) { this.width = width; this.height = width; }
    @Override
    public void setHeight(double height) { this.width = height; this.height = height; }

    public double getArea() { return 3.14 * getRadius() * getRadius(); }
    public double getCircumference() { return 2 * getRadius() * 3.14; }

    @Override
    public void displayInfo() {
        System.out.println("Circle [Radius: " + getRadius()
                + ", Area: " + getArea() + ", Circumference: " + getCircumference() + "]");
    }
}