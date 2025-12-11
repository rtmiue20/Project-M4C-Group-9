package AST_Project;

// Import các thư viện ANTLR (từ file .jar)
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker; // <- Quan trọng cho Phân tích Ngữ nghĩa

// Import thư viện Java
import java.util.List;

/**
 * Lớp này dùng để chạy thử nghiệm (có hàm main).
 * Nó chứa 2 quy trình:
 * 1. Hàm check(): Chỉ để kiểm tra Lỗi Cú pháp (Syntax Errors).
 * 2. Hàm main(): Chạy tất cả các Ca kiểm thử (Test Cases), bao gồm
                  cả Lỗi Cú pháp và Lỗi Ngữ nghĩa (Semantic Errors).
 */
public class Test {

    /**
     * Quy trình 1: Chỉ kiểm tra LỖI CÚ PHÁP.
     * Phương thức này nhận mã nguồn và trả về danh sách lỗi cú pháp.
     *
     * @param javaCode Chuỗi mã nguồn cần kiểm tra.
     * @return Danh sách các đối tượng SyntaxError (sẽ rỗng nếu không có lỗi).
     */
    public List<SyntaxErrorListener.SyntaxError> check(String javaCode) {

        // 1. Tạo CharStream
        CharStream codeStream = CharStreams.fromString(javaCode);

        // 2. Tạo Lexer
        Java8Lexer lexer = new Java8Lexer(codeStream);

        // 3. Tạo dòng Token
        CommonTokenStream tokens = new CommonTokenStream(lexer);

        // 4. Tạo Parser
        Java8Parser parser = new Java8Parser(tokens);

        // 5. Gỡ bỏ listener mặc định
        parser.removeErrorListeners();

        // 6. Thêm listener tùy chỉnh (SyntaxErrorListener)
        SyntaxErrorListener customListener = new SyntaxErrorListener();
        parser.addErrorListener(customListener);

        // 7. Bắt đầu phân tích cú pháp
        ParseTree tree = parser.compilationUnit();

        // 8. Trả về danh sách lỗi
        return customListener.getErrors();
    }

    /**
     * Quy trình 2: Hàm main để chạy tất cả các thử nghiệm
     */
    public static void main(String[] args) {
    // Chuẩn bị dữ liệu : sử dụng Text Block để chuẩn bị
        // CA KIỂM THỬ 1: Lỗi Cú pháp (Thiếu ';')
        String buggyCode = """
            public class MyBuggyClass {
                public void myMethod() {
                    int x = 10
                    String y = "hello";
                }
            }
        """;

        // CA KIỂM THỬ 2: Sạch Cú pháp (và Ngữ nghĩa)
        String cleanCode = """
            public class MyCleanClass {
                public void myMethod() {
                    int x = 10;
                    String y = "hello";
                }
            }
        """;

        // CA KIỂM THỬ 3: Sạch Cú pháp, LỖI Ngữ nghĩa (Chưa gán giá trị)
        String semanticBugCode = """
            public class MySemanticBug {
                public void myMethod(int y) {
                    int x; // 'x' được khai báo
                    
                    // Gán giá trị nếu y > 0
                    if (y > 0) {
                        x = 10;
                    }
                    
                    // LỖI: Nếu y <= 0, 'x' sẽ bị sử dụng mà chưa được gán
                    System.out.println(x); 
                }
            }
        """;

        // CA KIỂM THỬ 4: Sạch Cú pháp, LỖI Ngữ nghĩa (Sai kiểu dữ liệu)
        String semanticBugCode_TypeMismatch = """
            public class MyTypeBug {
                public void myMethod() {
                    int x = "Hello"; // Lỗi 1: Type Mismatch
                    String s;
                    s = 10;          // Lỗi 2: Type Mismatch
                }
            }
        """;
    // Thử nghiệm

        // Tạo đối tượng checker để gọi hàm check()
        Test checker = new Test();

        // --- 1. Chạy Kiểm tra Code Lỗi (Cú pháp) ---
        System.out.println("--- 1. Kiểm tra Code Lỗi (Cú pháp) ---");
        List<SyntaxErrorListener.SyntaxError> errors = checker.check(buggyCode);

        if (errors.isEmpty()) {
            System.out.println("Kết quả: KHÔNG CÓ LỖI CÚ PHÁP.");
        } else {
            System.out.println("Kết quả: Tìm thấy " + errors.size() + " lỗi:");
            errors.forEach(System.out::println);
        }

        // --- 2. Chạy Kiểm tra Code Sạch (Cú pháp) ---
        System.out.println("\n--- 2. Kiểm tra Code Sạch (Cú pháp) ---");
        List<SyntaxErrorListener.SyntaxError> noErrors = checker.check(cleanCode);

        if (noErrors.isEmpty()) {
            System.out.println("Kết quả: KHÔNG CÓ LỖI CÚ PHÁP.");
        } else {
            System.out.println("Kết quả: Tìm thấy " + noErrors.size() + " lỗi:");
            noErrors.forEach(System.out::println);
        }


        // --- 3. KIỂM TRA LỖI NGỮ NGHĨA (Chưa gán) ---
        // (Đây là quy trình 2 bước: 1. Check Cú pháp, 2. Check Ngữ nghĩa)
        System.out.println("\n--- 3. Kiểm tra Code Lỗi (Ngữ nghĩa - Chưa gán) ---");
        System.out.println("Đang phân tích code:\n" + semanticBugCode);

        // 1. Tạo Parse Tree (Làm lại các bước như hàm check())
        CharStream codeStream_TC3 = CharStreams.fromString(semanticBugCode);
        Java8Lexer lexer_TC3 = new Java8Lexer(codeStream_TC3);
        CommonTokenStream tokens_TC3 = new CommonTokenStream(lexer_TC3);
        Java8Parser parser_TC3 = new Java8Parser(tokens_TC3);

        parser_TC3.removeErrorListeners();
        SyntaxErrorListener syntaxListener_TC3 = new SyntaxErrorListener();
        parser_TC3.addErrorListener(syntaxListener_TC3);

        ParseTree tree_TC3 = parser_TC3.compilationUnit();

        // 2. KIỂM TRA LỖI CÚ PHÁP
        List<SyntaxErrorListener.SyntaxError> syntaxErrors_TC3 = syntaxListener_TC3.getErrors();

        if (!syntaxErrors_TC3.isEmpty()) {
            System.out.println("Kết quả: Code bị LỖI CÚ PHÁP. Không phân tích ngữ nghĩa.");
            syntaxErrors_TC3.forEach(System.out::println);
        } else {
            // 3. KHÔNG CÓ LỖI CÚ PHÁP -> Chạy Phân tích Ngữ nghĩa (Bước 2 của đề tài)
            System.out.println("Kết quả: Code sạch cú pháp.");

            ParseTreeWalker walker = new ParseTreeWalker();
            MySemanticListener semanticListener = new MySemanticListener(); // Dùng Listener ngữ nghĩa
            walker.walk(semanticListener, tree_TC3);
        }

        // --- 4. KIỂM TRA LỖI NGỮ NGHĨA (KDL) ---
        System.out.println("\n--- 4. Kiểm tra Code Lỗi (Ngữ nghĩa - Sai kiểu) ---");
        // 1. Tạo Parse Tree
        CharStream codeStream_TC4 = CharStreams.fromString(semanticBugCode_TypeMismatch);
        Java8Lexer lexer_TC4 = new Java8Lexer(codeStream_TC4);
        CommonTokenStream tokens_TC4 = new CommonTokenStream(lexer_TC4);
        Java8Parser parser_TC4 = new Java8Parser(tokens_TC4);

        parser_TC4.removeErrorListeners();
        SyntaxErrorListener syntaxListener_TC4 = new SyntaxErrorListener();
        parser_TC4.addErrorListener(syntaxListener_TC4);

        ParseTree tree_TC4 = parser_TC4.compilationUnit();

        // 2. Kiểm tra lỗi cú pháp
        List<SyntaxErrorListener.SyntaxError> syntaxErrors_TC4 = syntaxListener_TC4.getErrors();

        if (!syntaxErrors_TC4.isEmpty()) {
            System.out.println("Kết quả: Code bị LỖI CÚ PHÁP. Không phân tích ngữ nghĩa.");
            syntaxErrors_TC4.forEach(System.out::println);
        } else {
            // 3. Không có lỗi cú pháp -> Chạy Phân tích Ngữ nghĩa
            System.out.println("Kết quả: Code sạch cú pháp.");

            ParseTreeWalker walker = new ParseTreeWalker();
            MySemanticListener semanticListener = new MySemanticListener(); // Dùng Listener ngữ nghĩa
            walker.walk(semanticListener, tree_TC4);
        }
    }
}