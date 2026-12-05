package features.productManagement;

import java.util.List;

public class Camera extends Product {

    private String cameraBrand;
    private String cameraLens;

    public Camera(String label, String desc, float discount, int quantity, float price, String brand, String lens) {
        super(label, desc, discount, quantity, price);
        cameraBrand = brand;
        cameraLens = lens;
    }

    public String getCameraBrand() {
        return cameraBrand;
    }

    public String getCameraLens() {
        return cameraLens;
    }

    public void setCameraBrand(String brand) {
        cameraBrand = brand;
    }

    public void setCameraLens(String lens) {
        cameraLens = lens;
    }

    @Override
    public String categoryCode() {
        return "CAM";
    }

    @Override
    public String productCategory() {
        return "Camera";
    }

    @Override
    protected List<String> categoryDetails() {
        return List.of("Brand: " + cameraBrand, "Lens: " + cameraLens);
    }
}
