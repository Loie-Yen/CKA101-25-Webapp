package memberReport.model;

import java.util.*;
import java.sql.*;

public class MemberReportJDBCDAO implements MemberReportDAO_interface {
	// 1. 定義資料庫連線資訊 (對齊你老師範例的 db01 與密碼 123456)
	String driver = "com.mysql.cj.jdbc.Driver";
	String url = "jdbc:mysql://localhost:3306/webond_project?serverTimezone=Asia/Taipei";
	String userid = "root";
	String passwd = "123456";

	// 2. 宣告 5 條會用到的 SQL 指令字串
	// 💡 傳統流水號設計：INSERT 的欄位與 VALUES 裡「完全不用寫 REPORT_ID」！
	private static final String INSERT_STMT = "INSERT INTO MEMBER_REPORT (REPORTER_ID, REPORTED_ID, REPORT_CATEGORY, REPORT_CONTENT, EVIDENCE_PATH, REPORT_STATUS) VALUES (?, ?, ?, ?, ?, 0)";

	// 後台修改：更新審核員、狀態、備註、扣分，並用 NOW() 讓資料庫帶入當下審核時間
	private static final String UPDATE = "UPDATE MEMBER_REPORT set EMPLOYEE_ID=?, REPORT_STATUS=?, ADMIN_NOTE=?, PROCESSED_AT=NOW(), VIOLATION_POINTS=? where REPORT_ID = ?";

	private static final String DELETE = "DELETE FROM MEMBER_REPORT where REPORT_ID = ?";

	private static final String GET_ONE_STMT = "SELECT REPORT_ID, REPORTER_ID, REPORTED_ID, EMPLOYEE_ID, REPORT_CATEGORY, REPORT_CONTENT, EVIDENCE_PATH, REPORT_STATUS, ADMIN_NOTE, CREATED_AT, PROCESSED_AT, VIOLATION_POINTS FROM MEMBER_REPORT where REPORT_ID = ?";

	private static final String GET_ALL_STMT = "SELECT REPORT_ID, REPORTER_ID, REPORTED_ID, EMPLOYEE_ID, REPORT_CATEGORY, REPORT_CONTENT, EVIDENCE_PATH, REPORT_STATUS, ADMIN_NOTE, CREATED_AT, PROCESSED_AT, VIOLATION_POINTS FROM MEMBER_REPORT order by CREATED_AT desc";

	// =========================================================================
	// 【功能 1】實作新增
	// =========================================================================
	@Override
	public void insert(MemberReportVO memberReportVO) {
		Connection con = null;
		PreparedStatement pstmt = null;

		try {
			Class.forName(driver); // 載入驅動
			con = DriverManager.getConnection(url, userid, passwd); // 取得連線
			pstmt = con.prepareStatement(INSERT_STMT); // 準備 SQL

			// 從傳進來的籃子 (memberReportVO) 裡挖出資料，對號入座填進 ? 占位符
			pstmt.setInt(1, memberReportVO.getReporterId());
			pstmt.setInt(2, memberReportVO.getReportedId());
			pstmt.setInt(3, memberReportVO.getReportCategory());
			pstmt.setString(4, memberReportVO.getReportContent());
			pstmt.setString(5, memberReportVO.getEvidencePath());

			// 🚀 直接執行！因為是傳統流水號，所以完全不用像老師那樣去寫 executeUpdate("set auto_...")
			pstmt.executeUpdate();

		} catch (ClassNotFoundException e) {
			throw new RuntimeException("無法載入資料庫驅動. " + e.getMessage());
		} catch (SQLException se) {
			throw new RuntimeException("資料庫發生錯誤. " + se.getMessage());
		} finally {
			// 嚴謹的資源釋放，不管成功失敗，最後一定在 finally 關閉開闢的通道與連線
			if (pstmt != null) {
				try {
					pstmt.close();
				} catch (SQLException se) {
					se.printStackTrace(System.err);
				}
			}
			if (con != null) {
				try {
					con.close();
				} catch (Exception e) {
					e.printStackTrace(System.err);
				}
			}
		}
	}

	// =========================================================================
	// 【功能 2】實作更新 (後台審核)
	// =========================================================================
	@Override
	public void update(MemberReportVO memberReportVO) {
		Connection con = null;
		PreparedStatement pstmt = null;

		try {
			Class.forName(driver);
			con = DriverManager.getConnection(url, userid, passwd);
			pstmt = con.prepareStatement(UPDATE);

			pstmt.setInt(1, memberReportVO.getEmployeeId());
			pstmt.setInt(2, memberReportVO.getReportStatus());
			pstmt.setString(3, memberReportVO.getAdminNote());
			pstmt.setObject(4, memberReportVO.getViolationPoints());
			pstmt.setInt(5, memberReportVO.getReportId()); // WHERE 條件需要的主鍵

			pstmt.executeUpdate();

		} catch (ClassNotFoundException e) {
			throw new RuntimeException("無法載入資料庫驅動. " + e.getMessage());
		} catch (SQLException se) {
			throw new RuntimeException("資料庫發生錯誤. " + se.getMessage());
		} finally {
			if (pstmt != null) {
				try {
					pstmt.close();
				} catch (SQLException se) {
					se.printStackTrace(System.err);
				}
			}
			if (con != null) {
				try {
					con.close();
				} catch (Exception e) {
					e.printStackTrace(System.err);
				}
			}
		}
	}

	// =========================================================================
	// 【功能 3】實作刪除
	// =========================================================================
	@Override
	public void delete(Integer reportId) {
		Connection con = null;
		PreparedStatement pstmt = null;

		try {
			Class.forName(driver);
			con = DriverManager.getConnection(url, userid, passwd);
			pstmt = con.prepareStatement(DELETE);

			pstmt.setInt(1, reportId); // 傳入想刪除的流水號案號
			pstmt.executeUpdate();

		} catch (ClassNotFoundException e) {
			throw new RuntimeException("無法載入資料庫驅動. " + e.getMessage());
		} catch (SQLException se) {
			throw new RuntimeException("資料庫發生錯誤. " + se.getMessage());
		} finally {
			if (pstmt != null) {
				try {
					pstmt.close();
				} catch (SQLException se) {
					se.printStackTrace(System.err);
				}
			}
			if (con != null) {
				try {
					con.close();
				} catch (Exception e) {
					e.printStackTrace(System.err);
				}
			}
		}
	}

	// =========================================================================
		// 【功能 4】實作主鍵查詢單筆 —— 修正精準判斷 NULL 安全版本
		// =========================================================================
		@Override
		public MemberReportVO findByPrimaryKey(Integer reportId) {
			MemberReportVO memberReportVO = null;
			Connection con = null;
			PreparedStatement pstmt = null;
			ResultSet rs = null; // 查詢需要宣告 ResultSet 來收表格資料

			try {
				Class.forName(driver);
				con = DriverManager.getConnection(url, userid, passwd);
				pstmt = con.prepareStatement(GET_ONE_STMT);

				pstmt.setInt(1, reportId);
				rs = pstmt.executeQuery(); // 執行查詢

				// 💡 修正點 1：單筆查詢用 if 判斷即可，不需用 while 迴圈跑
				if (rs.next()) {
					memberReportVO = new MemberReportVO(); // 建立一個全新的 VO 空籃子

					// 把資料庫表格欄位裡的值一個個挖出來，儲存進 VO 物件
					memberReportVO.setReportId(rs.getInt("REPORT_ID"));
					memberReportVO.setReporterId(rs.getInt("REPORTER_ID"));
					memberReportVO.setReportedId(rs.getInt("REPORTED_ID"));
					
					// 💡 修正點 2：解決 EMPLOYEE_ID 欄位為 NULL 卻被 JDBC 誤轉為 0 的問題
					int employeeId = rs.getInt("EMPLOYEE_ID");
					memberReportVO.setEmployeeId(rs.wasNull() ? null : employeeId);
					
					memberReportVO.setReportCategory(rs.getInt("REPORT_CATEGORY"));
					memberReportVO.setReportContent(rs.getString("REPORT_CONTENT"));
					memberReportVO.setEvidencePath(rs.getString("EVIDENCE_PATH"));
					memberReportVO.setReportStatus(rs.getInt("REPORT_STATUS"));
					memberReportVO.setAdminNote(rs.getString("ADMIN_NOTE"));
					memberReportVO.setCreatedAt(rs.getTimestamp("CREATED_AT"));
					memberReportVO.setProcessedAt(rs.getTimestamp("PROCESSED_AT"));
					
					// 💡 修正點 3：解決 VIOLATION_POINTS 欄位為 NULL 卻被 JDBC 誤轉為 0 的問題
					int violationPoints = rs.getInt("VIOLATION_POINTS");
					memberReportVO.setViolationPoints(rs.wasNull() ? null : violationPoints);
				}

			} catch (ClassNotFoundException e) {
				throw new RuntimeException("無法載入資料庫驅動. " + e.getMessage());
			} catch (SQLException se) {
				throw new RuntimeException("資料庫發生錯誤. " + se.getMessage());
			} finally {
				// 除了 pstmt 與 con，rs（結果集）用完也必須關閉
				if (rs != null) {
					try {
						rs.close();
					} catch (SQLException se) {
						se.printStackTrace(System.err);
					}
				}
				if (pstmt != null) {
					try {
						pstmt.close();
					} catch (SQLException se) {
						se.printStackTrace(System.err);
					}
				}
				if (con != null) {
					try {
						con.close();
					} catch (Exception e) {
						e.printStackTrace(System.err);
					}
				}
			}
			return memberReportVO; // 把包好單筆資料的籃子丟回去
		}

	// =========================================================================
	// 【功能 5】實作查詢全部清單
	// =========================================================================
	@Override
	public List<MemberReportVO> getAll() {
		List<MemberReportVO> list = new ArrayList<MemberReportVO>(); // 建立一個大箱子容器
		MemberReportVO memberReportVO = null;

		Connection con = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			Class.forName(driver);
			con = DriverManager.getConnection(url, userid, passwd);
			pstmt = con.prepareStatement(GET_ALL_STMT);
			rs = pstmt.executeQuery();

			// 用 while 迴圈不斷 rs.next()，只要資料庫還有下一列數據，就繼續跑
			while (rs.next()) {
				memberReportVO = new MemberReportVO(); // 每發現一筆，就開一個新籃子

				memberReportVO.setReportId(rs.getInt("REPORT_ID"));
				memberReportVO.setReporterId(rs.getInt("REPORTER_ID"));
				memberReportVO.setReportedId(rs.getInt("REPORTED_ID"));
				memberReportVO.setEmployeeId(rs.getInt("EMPLOYEE_ID"));
				memberReportVO.setReportCategory(rs.getInt("REPORT_CATEGORY"));
				memberReportVO.setReportContent(rs.getString("REPORT_CONTENT"));
				memberReportVO.setEvidencePath(rs.getString("EVIDENCE_PATH"));
				memberReportVO.setReportStatus(rs.getInt("REPORT_STATUS"));
				memberReportVO.setAdminNote(rs.getString("ADMIN_NOTE"));
				memberReportVO.setCreatedAt(rs.getTimestamp("CREATED_AT"));
				memberReportVO.setProcessedAt(rs.getTimestamp("PROCESSED_AT"));
				memberReportVO.setViolationPoints(rs.getInt("VIOLATION_POINTS"));

				list.add(memberReportVO); // 裝滿一籃，就塞進大箱子 (List) 裡
			}

		} catch (ClassNotFoundException e) {
			throw new RuntimeException("無法載入資料庫驱动. " + e.getMessage());
		} catch (SQLException se) {
			throw new RuntimeException("資料庫發生錯誤. " + se.getMessage());
		} finally {
			if (rs != null) {
				try {
					rs.close();
				} catch (SQLException se) {
					se.printStackTrace(System.err);
				}
			}
			if (pstmt != null) {
				try {
					pstmt.close();
				} catch (SQLException se) {
					se.printStackTrace(System.err);
				}
			}
			if (con != null) {
				try {
					con.close();
				} catch (Exception e) {
					e.printStackTrace(System.err);
				}
			}
		}
		return list; // 回傳塞滿所有檢舉案的箱子
	}
}