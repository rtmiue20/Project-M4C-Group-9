package AST_Project;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp tùy chỉnh để "hứng" các lỗi cú pháp từ Parser.
 * Kế thừa từ BaseErrorListener để chỉ phải ghi đè
 */
public class SyntaxErrorListener extends BaseErrorListener {
    // Một danh sách để lưu trữ tất cả các lỗi tìm thấy.
    private final List<SyntaxError> errors = new ArrayList<>();

    // Phương thức công khai để lấy danh sách lỗi sau khi phân tích
    public List<SyntaxError> getErrors() {
        return errors;
    }
    // Kiểm tra xem có lỗi nào không
    public boolean hasErrors() {
        return !this.errors.isEmpty();
    }
    /**
     * Phương thức này được ANTLR gọi tự động MỖI KHI phát hiện lỗi.
     *
     * @param recognizer       Trình phân tích (parser)
     * @param offendingSymbol  Token gây ra lỗi
     * @param line             Số dòng xảy ra lỗi
     * @param charPositionInLine Vị trí cột (ký tự) trong dòng
     * @param msg              Thông điệp lỗi
     * @param e                Ngoại lệ (nếu có)
     */
    @Override
    public void syntaxError(Recognizer<?, ?> recognizer,
                            Object offendingSymbol,
                            int line,
                            int charPositionInLine,
                            String msg,
                            RecognitionException e) {

        // Thay vì in ra console (hành vi mặc định),
        // chúng ta tạo một đối tượng lỗi và thêm vào danh sách.
        String symbolText = (offendingSymbol != null) ? offendingSymbol.toString() : "";
        SyntaxError error = new SyntaxError(line, charPositionInLine, msg, symbolText);
        this.errors.add(error);
    }
    /**
     * Một lớp nội bộ (hoặc class riêng) để lưu trữ thông tin lỗi
     * một cách có cấu trúc.
     */
    public static class SyntaxError {
        private final int line;
        private final int charPositionInLine;
        private final String message;
        private final String offendingSymbol;

        public SyntaxError(int line, int charPositionInLine, String message, String offendingSymbol) {
            this.line = line;
            this.charPositionInLine = charPositionInLine;
            this.message = message;
            this.offendingSymbol = offendingSymbol;
        }
        @Override
        public String toString() {
            return String.format("LỖI CÚ PHÁP: Dòng %d:%d - %s (gần ký tự: %s)",
                    line, charPositionInLine, message, offendingSymbol);
        }
    }
}
