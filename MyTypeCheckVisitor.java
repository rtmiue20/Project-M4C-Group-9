package AST_Project;

import java.util.Map;

/**
 * Visitor (Người ghé thăm) chuyên biệt để tính toán và trả về
   kiểu dữ liệu (dưới dạng String) của một biểu thức (Expression).
 */
public class MyTypeCheckVisitor extends Java8ParserBaseVisitor<String> {

    // "Bộ nhớ" (Bảng Ký hiệu) được chia sẻ từ Listener chính
    private Map<String, String> variableTypes;

    public MyTypeCheckVisitor(Map<String, String> variableTypes) {
        this.variableTypes = variableTypes;
    }
    /**
     * Chỉ lấy kết quả đầu tiên tìm thấy (tránh duyệt sâu không cần thiết).
     */
    @Override
    protected String aggregateResult(String aggregate, String nextResult) {
        if (aggregate != null) return aggregate;
        return nextResult;
    }
    // --- Các nút lá (Leaf Nodes) trả về kiểu ---
    /**
     * Thăm một hằng số (ví dụ: 10, "Hello")
     */
    @Override
    public String visitLiteral(Java8Parser.LiteralContext ctx) {
        if (ctx.IntegerLiteral() != null) return "int";
        if (ctx.StringLiteral() != null) return "String";
        if (ctx.BooleanLiteral() != null) return "boolean";
        if (ctx.FloatingPointLiteral() != null) return "double";
        return "unknown_literal";
    }
    /**
     * Thăm một tên biến (ví dụ: y = x, thì 'x' là ExpressionName)
     */
    @Override
    public String visitExpressionName(Java8Parser.ExpressionNameContext ctx) {
        String varName = ctx.getText();
        // Tra cứu kiểu của biến 'x' trong "bộ nhớ"
        return variableTypes.getOrDefault(varName, "unknown_var");
    }
}