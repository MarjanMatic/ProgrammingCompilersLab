import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.Stack;

public class SyntaxAnalyzer {
	private MPLexer lexer;
	
	private final int[] TOKEN_COLUMN = new int[18];
	
	private final int AE = 100;
	private final int NL = 101;
	private final int NL_ = 102;
	private final int E = 103;
	private final int E_ = 104;
	private final int T = 105;
	
	private final int[][] RULES = {
			{sym.FOR, sym.ID, sym.IN, sym.LEFTSQRPAR, NL, sym.RIGHTSQRPAR, sym.APPLY, E},
			{sym.ID, NL_},
			{sym.COMMA, sym.ID, NL_},
			{},
			{T, E_},
			{sym.PLUS, T, E_},
			{},
			{sym.ID},
			{sym.CONST}
	};
	
	private int[][] M;
	private int ACC = 100;
	
	enum EntryType {
		POP, RULE, ACC, ERR
	}
	static class MatrixEntry {
		EntryType type;
		int ruleIndex;
		
		MatrixEntry(EntryType type) {
			if (type == EntryType.RULE)
				throw new IllegalArgumentException("Rule type requires rule index!");
			this.type = type;
			this.ruleIndex = -1;
		}
		
		MatrixEntry(EntryType type, int ruleIndex) {
			this.type = type;
			this.ruleIndex = ruleIndex - 1;
		}
	}
	
	private int getRow(int value) {
		if (value >= 100)
			return value - 100;
		else if (TOKEN_COLUMN[value] != -1)
			return TOKEN_COLUMN[value] + 6;
		return -1;		
	}
	
	private MatrixEntry getMatrixEntry(int stackTop, int lookahead) {
		int row = getRow(stackTop);
		int column = TOKEN_COLUMN[lookahead];
		System.out.println(row + " " + column);
		if (row == -1 || column == -1 || M[row][column] == -1)
			return new MatrixEntry(EntryType.ERR);
		
		if (M[row][column] == ACC)
			return new MatrixEntry(EntryType.ACC);
		else if (M[row][column] == 0)
			return new MatrixEntry(EntryType.POP);
		
		return new MatrixEntry(EntryType.RULE, M[row][column]);
	}
	
	private void initTables() {
		for (int i=0;i < TOKEN_COLUMN.length;i++)
			TOKEN_COLUMN[i] = -1;
		
		TOKEN_COLUMN[sym.FOR] = 0;
		TOKEN_COLUMN[sym.ID] = 1;
		TOKEN_COLUMN[sym.IN] = 2;
		TOKEN_COLUMN[sym.LEFTSQRPAR] = 3;
		TOKEN_COLUMN[sym.RIGHTSQRPAR] = 4;
		TOKEN_COLUMN[sym.APPLY] = 5;
		TOKEN_COLUMN[sym.COMMA] = 6;
		TOKEN_COLUMN[sym.PLUS] = 7;
		TOKEN_COLUMN[sym.CONST] = 8;
		TOKEN_COLUMN[sym.EOF] = 9;
		
		int rows = 16;
		int columns = 10;
		M = new int[rows][columns];
		for (int i=0;i<rows;i++) {
			for (int j=0;j<columns;j++) {
				M[i][j] = -1; // err
			}
		}
		
		int diff = rows - columns;
		for (int i=diff;i<rows;i++)
			M[i][i - diff] = 0; // pop
		M[rows-1][columns-1] = ACC;
		
		
		// rule indexes
		M[0][0] = 1;
		M[1][1] = 2;
		M[2][6] = 3;
		M[2][4] = 4;
		M[3][1] = 5;
		M[3][8] = 6;
		M[4][7] = 6;
		M[4][9] = 7;
		M[5][1] = 8;
		M[5][8] = 9;
	}
	
	public SyntaxAnalyzer(Reader reader) {
		initTables();
		lexer = new MPLexer(reader);
	}
	
	public boolean SA_LL1() throws IOException {
		Stack<Integer> stack = new Stack<>();
		stack.push(sym.EOF);
		stack.push(AE);
		
		boolean success = false;
		boolean error = false;
		var next = lexer.next_token();
		
		do {
			int top = stack.peek();
			System.out.println("index: " + next.m_index);
			var entry = getMatrixEntry(top, next.m_index);
			
			switch(entry.type) {
			case POP:
				stack.pop();
				next = lexer.next_token();
				break;
			case RULE:
				int el = stack.pop();
				int index = entry.ruleIndex;
				System.out.println("Rule index: " + index);
				for (int i=RULES[index].length - 1;i>=0;i--)
					stack.push(RULES[index][i]);
				break;
			case ACC:
				success = true;
				break;
			case ERR:
				System.out.println("Got err");
			default:
				error = true;
				break;
			}
		} while(!(success || error));
		
		return success;
	}
	
	public static void main(String[] args) {
		if (args.length == 0) {
			System.out.println("Niste uneli putanju do fajla");
			return;
		}
		
		try(FileReader reader = new FileReader(args[0])) {
			SyntaxAnalyzer sa = new SyntaxAnalyzer(reader);
			System.out.println(sa.SA_LL1());
		} catch(IOException e) {
			System.out.println("Greska pri otvaranju fajla: " + e.getMessage());
		}
	}
}