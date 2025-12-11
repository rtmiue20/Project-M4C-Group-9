package AST_Project;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Listener (Người lắng nghe) chính, "đi dạo" trên cây để:
 * 1. Xây dựng Bảng Ký hiệu (Symbol Table)
 * 2. Tìm lỗi "Sử dụng trước khi gán"
 * 3. Tìm lỗi "Không khớp Kiểu dữ liệu" (Type Mismatch)
 */
public class MySemanticListener extends Java8ParserBaseListener {

    // Bảng Ký hiệu (Symbol Table) Đơn giản

    // "Nhớ" kiểu của biến (ví dụ: "x" -> "int")
    private Map<String, String> variableTypes = new HashMap<>();

    // "Nhớ" biến nào đã được gán giá trị
    private Set<String> initializedVariables = new HashSet<>();

    /**
     * Xóa sạch "bộ nhớ" khi bắt đầu phân tích một hàm mới
     */
    @Override
    public void enterMethodBody(Java8Parser.MethodBodyContext ctx) {
        variableTypes.clear();
        initializedVariables.clear();
    }

    /**
     * Sự kiện: Khi một biến được KHAI BÁO
     * (Ví dụ: int x = 10;)
     * Đây là nơi chúng ta GHI VÀO Bảng Ký hiệu
     */
    @Override
    public void enterLocalVariableDeclaration(Java8Parser.LocalVariableDeclarationContext ctx) {
        // Lấy kiểu bên trái (ví dụ: "int")
        String expectedType = ctx.unannType().getText();

        for (Java8Parser.VariableDeclaratorContext varCtx : ctx.variableDeclaratorList().variableDeclarator()) {
            String varName = varCtx.variableDeclaratorId().getText();

            // "Nhớ" lại: "x" là kiểu "int"
            variableTypes.put(varName, expectedType);

            // Nếu biến được gán giá trị ngay (ví dụ: int x = "Hello")
            if (varCtx.variableInitializer() != null) {
                // Đánh dấu là đã gán
                initializedVariables.add(varName);

                // Thuê Visitor để tính kiểu dữ liệu bên phải
                MyTypeCheckVisitor typeVisitor = new MyTypeCheckVisitor(this.variableTypes);
                String actualType = typeVisitor.visit(varCtx.variableInitializer().expression());

                // So sánh kiểu
                if (actualType != null && !actualType.startsWith("unknown") && !expectedType.equals(actualType)) {
                    System.err.println("==> LỖI NGỮ NGHĨA (Type Mismatch): Không thể gán kiểu '" +
                            actualType + "' cho biến '" + varName + "' có kiểu '" + expectedType + "'!");
                }
            }
        }
    }

    /**
     * Sự kiện: Khi một biến được GÁN GIÁ TRỊ (sau khi khai báo)
     * (Ví dụ: x = "Hello";)
     */
    @Override
    public void enterAssignment(Java8Parser.AssignmentContext ctx) {
        String varName = ctx.leftHandSide().getText();
        String expectedType = variableTypes.get(varName); // Tra cứu kiểu
        initializedVariables.add(varName); // Đánh dấu là đã gán

        // Thuê Visitor để tính kiểu dữ liệu bên phải
        MyTypeCheckVisitor typeVisitor = new MyTypeCheckVisitor(this.variableTypes);
        String actualType = typeVisitor.visit(ctx.expression());

        // So sánh kiểu
        if (expectedType != null && actualType != null && !actualType.startsWith("unknown")
                && !expectedType.equals(actualType)) {
            System.err.println("==> LỖI NGỮ NGHĨA (Type Mismatch): Không thể gán kiểu '" +
                    actualType + "' cho biến '" + varName + "' có kiểu '" + expectedType + "'!");
        }
    }

    /**
     * Sự kiện: Khi một biến bị SỬ DỤNG
     * (Tìm lỗi: Sử dụng trước khi gán)
     */
    @Override
    public void enterExpressionName(Java8Parser.ExpressionNameContext ctx) {
        String varName = ctx.getText();

        // Chỉ kiểm tra các biến do người dùng định nghĩa (tên thường)
        if (Character.isLowerCase(varName.charAt(0))) {
            // Kiểm tra xem biến đã có trong "bộ nhớ" đã gán chưa
            if (!initializedVariables.contains(varName)) {
                System.err.println("==> LỖI NGỮ NGHĨA (Initialization Error): Biến '" + varName +
                        "' có thể đang được sử dụng mà chưa được gán giá trị!");
            }
        }
    }
}