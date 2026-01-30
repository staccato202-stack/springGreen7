package nonogram;

public class PuzzleVO {
	private int pk;
	private int width;
	private int height;
	private String puzzleData;
	private String puzzleName;
	private int userKey;
	
	private String nick; //join data

	public int getPk() {
		return pk;
	}
	public void setPk(int pk) {
		this.pk = pk;
	}
	public String getPuzzleName() {
		return puzzleName;
	}
	public void setPuzzleName(String puzzleName) {
		this.puzzleName = puzzleName;
	}
	public String getNick() {
		return nick;
	}
	public void setNick(String nick) {
		this.nick = nick;
	}
	public int getWidth() {
		return width;
	}
	public void setWidth(int width) {
		this.width = width;
	}
	public int getHeight() {
		return height;
	}
	public void setHeight(int height) {
		this.height = height;
	}
	public String getPuzzleData() {
		return puzzleData;
	}
	public void setPuzzleData(String puzzleData) {
		this.puzzleData = puzzleData;
	}
	public int getUserKey() {
		return userKey;
	}
	public void setUserKey(int userKey) {
		this.userKey = userKey;
	}
}
