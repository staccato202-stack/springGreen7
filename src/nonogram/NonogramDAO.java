package nonogram;

import java.sql.SQLException;
import java.util.ArrayList;


public class NonogramDAO extends DBConn{
	
	public UserVO getUser(String id) {
		try {
			sql = "select * from user where id = ? limit 1";
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, id);
			rs = pstmt.executeQuery();
			
			if(rs.next()) {
				UserVO vo = new UserVO();	
				vo.setPk(rs.getInt("pk"));
				vo.setId(rs.getString("id"));
				vo.setPwHash(rs.getString("pw"));
				vo.setNick(rs.getString("nick"));
				return vo;
			}
		} catch (SQLException e) {
			System.out.println("SQL 오류(" + Util.getMethodName() + ") : " + e.getMessage());
		} finally {
			rsClose();
		}
		return null;
	}
	
	public UserVO getUser(int pk) {
		try {
			sql = "select * from user where pk = ? limit 1";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, pk);
			rs = pstmt.executeQuery();
			
			if(rs.next()) {
				UserVO vo = new UserVO();	
				vo.setPk(rs.getInt("pk"));
				vo.setId(rs.getString("id"));
				vo.setNick(rs.getString("nick"));
				return vo;
			}
		} catch (SQLException e) {
			System.out.println("SQL 오류(" + Util.getMethodName() + ") : " + e.getMessage());
		} finally {
			rsClose();
		}
		return null;
	}

	public int insertUser(UserVO vo) {
		try {
			sql = "insert into user set id = ?, pw = ?, nick = ?";
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, vo.getId());
			pstmt.setString(2, vo.getPwHash());
			pstmt.setString(3, vo.getNick());
			return pstmt.executeUpdate();
		} catch (SQLException e) {
			System.out.println("SQL 오류(" + Util.getMethodName() + ") : " + e.getMessage());
		} finally {
			pstmtClose();
		}
		return 0;
	}
	
	public ArrayList<PuzzleVO> getPuzzleList() {
		ArrayList<PuzzleVO> vos = new ArrayList<PuzzleVO>();
		try {
			sql = "select puzzle.*, user.nick from puzzle join user on user_key = user.pk order by puzzle.pk desc";
			pstmt = conn.prepareStatement(sql);
			rs = pstmt.executeQuery();
			
			while(rs.next()) {
				PuzzleVO vo = new PuzzleVO();
				vo.setPk(rs.getInt("pk"));
				vo.setWidth(rs.getInt("width"));
				vo.setHeight(rs.getInt("height"));
				vo.setPuzzleData(rs.getString("data"));
				vo.setPuzzleName(rs.getString("name"));
				vo.setNick(rs.getString("nick"));
				vos.add(vo);
			}
		} catch (SQLException e) {
			System.out.println("SQL 오류(" + Util.getMethodName() + ") : " + e.getMessage());
		} finally {
			rsClose();
		}
		return vos;
	}
	
	public int insertPuzzle(PuzzleVO vo) {
		try {
			sql = "insert into puzzle set width = ?, height = ?, data = ?, name = ?, user_key = ?";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, vo.getWidth());
			pstmt.setInt(2, vo.getHeight());
			pstmt.setString(3, vo.getPuzzleData());
			pstmt.setString(4, vo.getPuzzleName());
			pstmt.setInt(5, vo.getUserKey());
			return pstmt.executeUpdate();
		} catch (SQLException e) {
			System.out.println("SQL 오류(" + Util.getMethodName() + ") : " + e.getMessage());
		} finally {
			pstmtClose();
		}
		return 0;
	}
	
	public RankVO getRank(int puzzleKey, int userKey) {
		try {
			sql = "select ranking.pk, ranking.duration_milli, user.nick from ranking join user on user_key = user.pk where puzzle_key = ? and user_key = ? limit 1";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, puzzleKey);
			pstmt.setInt(2, userKey);
			rs = pstmt.executeQuery();
			if(rs.next()) {
				RankVO vo = new RankVO();
				vo.setPk(rs.getInt("pk"));
				vo.setPuzzleKey(puzzleKey);
				vo.setUserKey(userKey);
				vo.setNick(rs.getString("nick"));
				vo.setDurationMilli(rs.getInt("duration_milli"));
				return vo;
			}
		} catch (SQLException e) {
			System.out.println("SQL 오류(" + Util.getMethodName() + ") : " + e.getMessage());
		} finally {
			rsClose();
		}
		return null;
	}
	
	public int insertRank(RankVO vo) {
		try {
			sql = "insert into ranking set puzzle_key = ?, user_key = ?, duration_milli = ?";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, vo.getPuzzleKey());
			pstmt.setInt(2, vo.getUserKey());
			pstmt.setLong(3, vo.getDurationMilli());
			return pstmt.executeUpdate();
		} catch (SQLException e) {
			System.out.println("SQL 오류(" + Util.getMethodName() + ") : " + e.getMessage());
		} finally {
			pstmtClose();
		}
		return 0;
	}
	
	public int updateRank(RankVO vo) {
		try {
			sql = "update ranking set duration_milli = ? where pk = ? limit 1";
			pstmt = conn.prepareStatement(sql);
			pstmt.setLong(1, vo.getDurationMilli());
			pstmt.setInt(2, vo.getPk());
			return pstmt.executeUpdate();
		} catch (SQLException e) {
			System.out.println("SQL 오류(" + Util.getMethodName() + ") : " + e.getMessage());
		} finally {
			pstmtClose();
		}
		return 0;
	}
	
	public ArrayList<RankVO> getRankList(int puzzleKey){
		ArrayList<RankVO> vos = new ArrayList<RankVO>();
		try {
			sql = "select ranking.*, user.nick from ranking join user on user_key = user.pk"
					+ " where puzzle_key = ? order by duration_milli";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, puzzleKey);
			rs = pstmt.executeQuery();
			
			while(rs.next()) {
				RankVO vo = new RankVO();
				vo.setPk(rs.getInt("pk"));
				vo.setPuzzleKey(rs.getInt("puzzle_key"));
				vo.setUserKey(rs.getInt("user_key"));
				vo.setNick(rs.getString("nick"));
				vo.setDurationMilli(rs.getInt("duration_milli"));
				vos.add(vo);
			}
		} catch (SQLException e) {
			System.out.println("SQL 오류(" + Util.getMethodName() + ") : " + e.getMessage());
		} finally {
			rsClose();
		}
		return vos;
	}
	
}
