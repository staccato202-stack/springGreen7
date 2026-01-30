package nonogram;

public class RankVO {
	private int pk;
	private int puzzleKey;
	private int userKey;
	private int durationMilli;
	private String nick; // join data
	
	public int getPk() {
		return pk;
	}
	public void setPk(int pk) {
		this.pk = pk;
	}
	public int getPuzzleKey() {
		return puzzleKey;
	}
	public void setPuzzleKey(int puzzleKey) {
		this.puzzleKey = puzzleKey;
	}
	public int getUserKey() {
		return userKey;
	}
	public void setUserKey(int userKey) {
		this.userKey = userKey;
	}
	public int getDurationMilli() {
		return durationMilli;
	}
	public void setDurationMilli(int durationMilli) {
		this.durationMilli = durationMilli;
	}
	public String getNick() {
		return nick;
	}
	public void setNick(String nick) {
		this.nick = nick;
	}
}
