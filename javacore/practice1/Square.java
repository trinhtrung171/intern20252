package practice1;

public class Square extends Rectangle {
    public Square() { super(); }
    public Square(double side) { super(side, side); }

    public double getSide() { return width; }
    public void setSide(double side) { this.width = side; this.height = side; }

    @Override
    public void displayInfo() {
        System.out.println("Square [Side: " + getSide()
                + ", Area: " + getArea() + ", Perimeter: " + getPerimeter() + "]");
    }
}