package uz.example.imagegenerator.exception;

public class ImageApiException extends RuntimeException {
    private final int statusCode;

    public ImageApiException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public ImageApiException(String message) {
        super(message);
        this.statusCode = 500;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
