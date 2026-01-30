package nonogram;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FocusTraversalPolicy;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.SystemColor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.BevelBorder;
import javax.swing.border.MatteBorder;
import javax.swing.border.SoftBevelBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

class TabFocusOrder extends FocusTraversalPolicy{
	List<Component> order;
	
	public TabFocusOrder(List<Component> order){
		this.order = order;
	}

	@Override
	public Component getComponentAfter(Container aContainer, Component aComponent) {
		int idx = order.indexOf(aComponent);
    return order.get((idx + 1) % order.size());
	}

	@Override
	public Component getComponentBefore(Container aContainer, Component aComponent) {
		int idx = order.indexOf(aComponent);
    return order.get((idx - 1 + order.size()) % order.size());
	}

	@Override
	public Component getFirstComponent(Container aContainer) {
		return order.get(0);
	}

	@Override
	public Component getLastComponent(Container aContainer) {
		return order.get(order.size() - 1);
	}

	@Override
	public Component getDefaultComponent(Container aContainer) {
		return order.get(0);
	}
	
	public static void setOrder(JFrame frame, List<Component> order) {
		frame.setFocusTraversalPolicy(new TabFocusOrder(order));
	}
}

@SuppressWarnings("serial")
public class Nonogram extends JFrame{
	private JTextField[] loginInputList;
	private JTextField[] signUpInputList;
	private JTextField[] makeInputList;
	private List<Component> loginTabOrder;
	private List<Component> signUpTabOrder;
	private List<Component> makeTabOrder;
	
	private JLabel mainNickLabel;
	private JPanel mainPuzzleList;
	private JPanel makeCenterPanel;
	private JSpinner makeSpinnerX;
	private JSpinner makeSpinnerY;
	private JPanel playCenterPanel;
	private JPanel playLeftPanel;
	private JPanel playTopPanel;
	private JPanel playCellPanel;
	private JLabel playTimeLabel;
	private JLabel playPuzzleName;
	private JLabel rankYourRank;
	private JLabel rankPuzzleName;
	private JTable rankTable;
	private DefaultTableModel rankTableModel;
	private ArrayList<ArrayList<JPanel>> cellList = new ArrayList<ArrayList<JPanel>>();
	private MouseAdapter cellTouchListener;
	
	private NonogramDAO dao = new NonogramDAO();
	private UserVO currentUser;
	private PuzzleVO puzzle;
	private ArrayList<ArrayList<Integer>> xCountList = new ArrayList<ArrayList<Integer>>();
	private ArrayList<ArrayList<Integer>> yCountList = new ArrayList<ArrayList<Integer>>();
	private long startTime = 0;
	private Timer gameTimer;
	
	public static final Dimension CELL_SIZE = new Dimension(30, 30);
	public static final ImageIcon ICON_X = new ImageIcon(Nonogram.class.getResource("/res/img/x30.png"));
	public static final ImageIcon ICON_Q = new ImageIcon(Nonogram.class.getResource("/res/img/q30.png"));
	
	public Nonogram() {
		super("네모네모 로직");
		setSize(1000, 800);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setResizable(false);
		getContentPane().setLayout(new CardLayout(0, 0));
		
		initLoginPage();
		initSignUpPage();
		initMainPage();
		initMakePage();
		initPlayPage();
		initRankPage();
		
		changePage("login");
		
		setVisible(true);

		cellTouchListener = new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
      	if(puzzle != null && !gameTimer.isRunning()) {
      		return;
      	}
      	JPanel item = (JPanel)e.getSource();
        if (e.getButton() == MouseEvent.BUTTON1) {
      		item.setBackground(Color.BLACK);
      		if(puzzle != null) {
      			item.putClientProperty("value", 1);
      			((JLabel)item.getComponent(0)).setIcon(null);
      			clearCheck();
        	}
        } else if (e.getButton() == MouseEvent.BUTTON3) {
        	item.setBackground(Color.WHITE);
        	if(puzzle != null) {
        		int value = (int)item.getClientProperty("value");
        		switch(value) {
        			case 0:
        				item.putClientProperty("value", 2);
        				((JLabel)item.getComponent(0)).setIcon(ICON_X);
        				break;
        			case 2:
        				item.putClientProperty("value", 3);
        				((JLabel)item.getComponent(0)).setIcon(ICON_Q);
        				break;
        			default:
        				item.putClientProperty("value", 0);
        				((JLabel)item.getComponent(0)).setIcon(null);
        				break;
        		}
        		clearCheck();
        	}
        }
      }
		};
		
		//창 닫힐 때
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				super.windowClosed(e);
				dao.connClose();
			}
		});
	}
	
	//로그인 페이지
	void initLoginPage() {
		JPanel panelLogin = new JPanel();
		panelLogin.setLayout(new BorderLayout(0, 0));
		getContentPane().add(panelLogin, "login");
		
		JPanel panel = new JPanel();
		panel.setBorder(null);
		panelLogin.add(panel, BorderLayout.EAST);
		panel.setLayout(new BorderLayout(0, 0));
		
		JLabel lblRightImage = new JLabel("");
		lblRightImage.setIcon(new ImageIcon(Nonogram.class.getResource("/res/img/right.png")));
		panel.add(lblRightImage);
		
		JLabel lblNewLabel = new JLabel("");
		panel.add(lblNewLabel, BorderLayout.WEST);
		lblNewLabel.setIcon(new ImageIcon(Nonogram.class.getResource("/res/img/shadow.png")));
		
		JPanel panel_1 = new JPanel();
		panel_1.setBackground(new Color(255, 255, 255));
		panelLogin.add(panel_1, BorderLayout.CENTER);
		panel_1.setLayout(null);
		
		JLabel lblNewLabel_1 = new JLabel("네모로직");
		lblNewLabel_1.setFont(new Font("바탕체", Font.PLAIN, 50));
		lblNewLabel_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_1.setBounds(102, 152, 448, 110);
		panel_1.add(lblNewLabel_1);
		
		JLabel lblNewLabel_2 = new JLabel("아이디");
		lblNewLabel_2.setHorizontalAlignment(SwingConstants.RIGHT);
		lblNewLabel_2.setBounds(191, 487, 57, 15);
		panel_1.add(lblNewLabel_2);
		
		JLabel lblNewLabel_3 = new JLabel("비밀번호");
		lblNewLabel_3.setHorizontalAlignment(SwingConstants.RIGHT);
		lblNewLabel_3.setBounds(191, 512, 57, 15);
		panel_1.add(lblNewLabel_3);
		
		JTextField loginIdField = new JTextField();
		loginIdField.setBounds(260, 484, 116, 21);
		panel_1.add(loginIdField);
		loginIdField.setColumns(10);
		
		JPasswordField loginPasswordField = new JPasswordField();
		loginPasswordField.setBounds(260, 509, 116, 21);
		panel_1.add(loginPasswordField);
		
		JButton btnLogin = new JButton("로그인");
		btnLogin.setForeground(new Color(255, 255, 255));
		btnLogin.setBackground(SystemColor.textHighlight);
		btnLogin.setBounds(380, 484, 77, 45);
		panel_1.add(btnLogin);
		
		JButton btnSignUp = new JButton("회원가입");
		btnSignUp.setForeground(SystemColor.windowText);
		btnSignUp.setBackground(SystemColor.menu);
		btnSignUp.setBounds(260, 559, 116, 21);
		panel_1.add(btnSignUp);
		
		loginTabOrder = Arrays.asList(loginIdField, loginPasswordField, btnLogin, btnSignUp);
		loginInputList = new JTextField[]{
			loginIdField,
			loginPasswordField,
		};
		
		btnLogin.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String id = loginIdField.getText().trim();
				if(id.isEmpty()) {
					Util.alert("ID를 입력하세요.");
					loginIdField.requestFocus();
					return;
				}
				
				String pw = new String(loginPasswordField.getPassword());
				if(pw.isEmpty()) {
					Util.alert("비밀번호를 입력하세요.");
					loginPasswordField.requestFocus();
					return;
				}
				

				UserVO vo = dao.getUser(id);
				if(vo == null) {
					Util.alert("아이디 또는 비밀번호가 올바르지 않습니다.");
					return;
				}
				
				String hashPw;
				try {
					hashPw = Util.hashPassword(pw, id);
				}
				catch(Exception ex) {
					Util.alert("비밀번호가 암호화 실패");
					System.out.println("비밀번호 암호화 실패 : " + ex.getMessage());
					return;
				}
				
				if(!vo.getPwHash().equals(hashPw)) {
					Util.alert("아이디 또는 비밀번호가 올바르지 않습니다.");
					return;
				}
				
				currentUser = vo;
				changePage("main");
			}
		});

		btnSignUp.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				changePage("signUp");
			}
		});
		
		loginPasswordField.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if(e.getKeyCode() == KeyEvent.VK_ENTER) {
					btnLogin.doClick();
				}
			}
		});
	}
	
	//회원가입 페이지
	void initSignUpPage() {
		JPanel panelLogin = new JPanel();
		panelLogin.setLayout(new BorderLayout(0, 0));
		getContentPane().add(panelLogin, "signUp");
		
		JPanel panel = new JPanel();
		panel.setBorder(null);
		panelLogin.add(panel, BorderLayout.EAST);
		panel.setLayout(new BorderLayout(0, 0));
		
		JLabel lblRightImage = new JLabel("");
		lblRightImage.setIcon(new ImageIcon(Nonogram.class.getResource("/res/img/right.png")));
		panel.add(lblRightImage);
		
		JLabel lblNewLabel = new JLabel("");
		panel.add(lblNewLabel, BorderLayout.WEST);
		lblNewLabel.setIcon(new ImageIcon(Nonogram.class.getResource("/res/img/shadow.png")));
		
		JPanel panel_1 = new JPanel();
		panel_1.setBackground(new Color(255, 255, 255));
		panelLogin.add(panel_1, BorderLayout.CENTER);
		panel_1.setLayout(null);
		
		JLabel lblNewLabel_1 = new JLabel("회원가입");
		lblNewLabel_1.setFont(new Font("바탕체", Font.PLAIN, 50));
		lblNewLabel_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_1.setBounds(102, 152, 448, 110);
		panel_1.add(lblNewLabel_1);
		
		JLabel lblNewLabel_2 = new JLabel("아이디");
		lblNewLabel_2.setHorizontalAlignment(SwingConstants.RIGHT);
		lblNewLabel_2.setBounds(225, 340, 57, 15);
		panel_1.add(lblNewLabel_2);
		
		JLabel lblNewLabel_3 = new JLabel("비밀번호");
		lblNewLabel_3.setHorizontalAlignment(SwingConstants.RIGHT);
		lblNewLabel_3.setBounds(225, 365, 57, 15);
		panel_1.add(lblNewLabel_3);
		
		JTextField signUpIdField = new JTextField();
		signUpIdField.setBounds(294, 337, 116, 21);
		panel_1.add(signUpIdField);
		signUpIdField.setColumns(10);
		
		JPasswordField signUpPasswordField = new JPasswordField();
		signUpPasswordField.setBounds(294, 362, 116, 21);
		panel_1.add(signUpPasswordField);
		
		JButton btnSignUp = new JButton("가입하기");
		btnSignUp.setForeground(new Color(255, 255, 255));
		btnSignUp.setBackground(SystemColor.textHighlight);
		btnSignUp.setBounds(212, 512, 101, 45);
		panel_1.add(btnSignUp);
		
		JLabel lblNewLabel_4 = new JLabel("비밀번호확인");
		lblNewLabel_4.setHorizontalAlignment(SwingConstants.RIGHT);
		lblNewLabel_4.setBounds(210, 399, 73, 15);
		panel_1.add(lblNewLabel_4);
		
		JPasswordField signUpPasswordCheck = new JPasswordField();
		signUpPasswordCheck.setBounds(294, 394, 116, 21);
		panel_1.add(signUpPasswordCheck);
		
		JLabel lblNewLabel_5 = new JLabel("닉네임");
		lblNewLabel_5.setHorizontalAlignment(SwingConstants.RIGHT);
		lblNewLabel_5.setBounds(225, 448, 57, 15);
		panel_1.add(lblNewLabel_5);
		
		JTextField signUpNickField = new JTextField();
		signUpNickField.setColumns(10);
		signUpNickField.setBounds(294, 445, 116, 21);
		panel_1.add(signUpNickField);
		
		JButton btnCancel = new JButton("취소");
		btnCancel.setForeground(SystemColor.windowText);
		btnCancel.setBackground(SystemColor.menu);
		btnCancel.setBounds(335, 512, 101, 45);
		panel_1.add(btnCancel);
		
		signUpTabOrder = Arrays.asList(signUpIdField, signUpPasswordField, signUpPasswordCheck,
			signUpNickField, btnSignUp, btnCancel);
		signUpInputList = new JTextField[]{
			signUpIdField,
			signUpPasswordField,
			signUpPasswordCheck,
			signUpNickField
		};

		btnSignUp.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String id = signUpIdField.getText().trim();
				String regex = "^[a-z][a-z0-9]{3,}$";
				if(!id.matches(regex)) {
					Util.alert("ID는 영문소문자로 시작하고, 영문소문자와 숫자 조합으로만 4글자 이상으로 만들어주세요.");
					signUpIdField.requestFocus();
					return;
				}
				
				String pw = new String(signUpPasswordField.getPassword());
				if(pw.length() < 4) {
					Util.alert("비밀번호를 4자 이상 입력하세요.");
					signUpPasswordField.requestFocus();
					return;
				}
				
				String pwCheck = new String(signUpPasswordCheck.getPassword());
				if(pwCheck.isEmpty()) {
					Util.alert("비밀번호 확인을 입력하세요.");
					signUpPasswordCheck.requestFocus();
					return;
				}
				if(!pw.equals(pwCheck)) {
					Util.alert("비밀번호 확인과 불일치합니다.");
					signUpPasswordCheck.requestFocus();
					return;
				}
				
				String nick = signUpNickField.getText().trim();
				if(nick.isEmpty()) {
					Util.alert("닉네임을 입력하세요.");
					signUpNickField.requestFocus();
					return;
				}
				
				UserVO vo = dao.getUser(id);
				if(vo != null) {
					Util.alert("사용할 수 없는 ID 입니다.");
					signUpIdField.requestFocus();
					return;
				}
				
				String hashPw;
				try {
					hashPw = Util.hashPassword(pw, id);
				}
				catch(Exception ex) {
					Util.alert("비밀번호 암호화 실패");
					System.out.println("패스워드 암호화 실패 : " + ex.getMessage());
					return;
				}
				vo = new UserVO();
				vo.setId(id);
				vo.setPwHash(hashPw);
				vo.setNick(nick);
				
				int res = dao.insertUser(vo);
				if(res > 0) {
					Util.alert("회원가입에 성공했습니다. 로그인 해주세요.");
					changePage("login");
				}
				else {
					Util.alert("회원가입에 실패하였습니다.");
				}
			}
		});
		
		btnCancel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				changePage("login");
			}
		});
	}
	
	//메인 페이지
	void initMainPage() {
		JPanel panelList = new JPanel();
		getContentPane().add(panelList, "main");
		panelList.setLayout(null);

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.setBounds(0, 0, 784, 761);
		panelList.add(scrollPane);
		
		mainPuzzleList = new JPanel();
		scrollPane.setViewportView(mainPuzzleList);
		mainPuzzleList.setLayout(new BoxLayout(mainPuzzleList, BoxLayout.Y_AXIS));

		JPanel panel2 = new JPanel();
		panel2.setBounds(784, 0, 200, 761);
		panel2.setAlignmentX(Component.RIGHT_ALIGNMENT);
		panel2.setBackground(new Color(4, 106, 173));
		panelList.add(panel2);
		panel2.setLayout(null);
		
		JButton btnLogout = new JButton("로그아웃");
		btnLogout.setBounds(18, 697, 170, 40);
		panel2.add(btnLogout);
		
		JButton btnMakePuzzle = new JButton("퍼즐제작");
		btnMakePuzzle.setBounds(18, 301, 170, 40);
		panel2.add(btnMakePuzzle);
		
		JLabel lblNewLabel_5 = new JLabel("퍼즐목록");
		lblNewLabel_5.setFont(new Font("바탕", Font.PLAIN, 30));
		lblNewLabel_5.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_5.setForeground(SystemColor.text);
		lblNewLabel_5.setBounds(34, 62, 133, 42);
		panel2.add(lblNewLabel_5);
		
		mainNickLabel = new JLabel("New label");
		mainNickLabel.setForeground(SystemColor.text);
		mainNickLabel.setHorizontalAlignment(SwingConstants.CENTER);
		mainNickLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
		mainNickLabel.setBounds(18, 653, 170, 30);
		panel2.add(mainNickLabel);
		
		btnMakePuzzle.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				changePage("make");
			}
		});

		btnLogout.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				changePage("login");
			}
		});
	}
	
	//퍼즐제작 페이지
	void initMakePage() {
		JPanel panelPuzzle = new JPanel();
		getContentPane().add(panelPuzzle, "make");
		panelPuzzle.setLayout(null);

		JPanel panel = new JPanel(new BorderLayout());
		panel.setBounds(0, 0, 784, 761);
		JPanel centerWrap = new JPanel(new GridBagLayout());
		
		panel.add(centerWrap, BorderLayout.CENTER);
		
		makeCenterPanel = new JPanel();
		centerWrap.add(makeCenterPanel);
		
		panelPuzzle.add(panel);

		JPanel panel2 = new JPanel();
		panel2.setBounds(784, 0, 200, 761);
		panel2.setAlignmentX(Component.RIGHT_ALIGNMENT);
		panel2.setBackground(new Color(4, 106, 173));
		panelPuzzle.add(panel2);
		panel2.setLayout(null);
		
		JButton btnBack = new JButton("메인으로");
		btnBack.setBounds(18, 697, 170, 40);
		panel2.add(btnBack);
		
		JButton btnMakePuzzle = new JButton("퍼즐제출");
		btnMakePuzzle.setBounds(18, 426, 170, 40);
		panel2.add(btnMakePuzzle);
		
		JLabel lblNewLabel_4 = new JLabel("퍼즐제작");
		lblNewLabel_4.setFont(new Font("바탕", Font.PLAIN, 30));
		lblNewLabel_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_4.setForeground(SystemColor.text);
		lblNewLabel_4.setBounds(34, 62, 133, 42);
		panel2.add(lblNewLabel_4);
		
		JLabel lblNewLabel_5 = new JLabel("가로크기");
		lblNewLabel_5.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
		lblNewLabel_5.setForeground(Color.WHITE);
		lblNewLabel_5.setBounds(18, 157, 57, 15);
		panel2.add(lblNewLabel_5);
		
		makeSpinnerX = new JSpinner();
		makeSpinnerX.setModel(new SpinnerNumberModel(10, 5, 15, 1));
		makeSpinnerX.setBounds(99, 154, 40, 22);
		panel2.add(makeSpinnerX);
		
		JLabel lblNewLabel_6 = new JLabel("세로크기");
		lblNewLabel_6.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
		lblNewLabel_6.setForeground(Color.WHITE);
		lblNewLabel_6.setBounds(18, 193, 57, 15);
		panel2.add(lblNewLabel_6);
		
		makeSpinnerY = new JSpinner();
		makeSpinnerY.setModel(new SpinnerNumberModel(10, 5, 15, 1));
		makeSpinnerY.setBounds(99, 192, 40, 22);
		panel2.add(makeSpinnerY);
		
		JLabel lblNewLabel_7 = new JLabel("퍼즐이름");
		lblNewLabel_7.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
		lblNewLabel_7.setForeground(Color.WHITE);
		lblNewLabel_7.setBounds(18, 237, 57, 15);
		panel2.add(lblNewLabel_7);
		
		JTextField makeNameField = new JTextField();
		makeNameField.setBounds(28, 262, 147, 22);
		panel2.add(makeNameField);
		makeNameField.setColumns(10);
		
		JLabel lblNewLabel_8 = new JLabel("좌클릭: 검정 칠하기");
		lblNewLabel_8.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
		lblNewLabel_8.setForeground(Color.WHITE);
		lblNewLabel_8.setBounds(18, 323, 149, 15);
		panel2.add(lblNewLabel_8);
		
		JLabel lblNewLabel_9 = new JLabel("우클릭: 흰색 칠하기");
		lblNewLabel_9.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
		lblNewLabel_9.setForeground(Color.WHITE);
		lblNewLabel_9.setBounds(18, 356, 149, 15);
		panel2.add(lblNewLabel_9);
		
		makeTabOrder = Arrays.asList(
				((JSpinner.DefaultEditor)makeSpinnerX.getEditor()).getTextField(),
				((JSpinner.DefaultEditor)makeSpinnerY.getEditor()).getTextField(),
				makeNameField, btnMakePuzzle, btnBack);
		makeInputList = new JTextField[]{
			makeNameField
		};
		
		btnBack.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				changePage("main");
			}
		});
		
		ChangeListener change = new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				resizeMakePuzzle((int)makeSpinnerX.getValue(), (int)makeSpinnerY.getValue());
			}
		};

		makeSpinnerX.addChangeListener(change);
		makeSpinnerY.addChangeListener(change);
		
		btnMakePuzzle.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String name = makeNameField.getText().trim();
				if(name.isEmpty()) {
					Util.alert("퍼즐이름을 입력하세요.");
					makeNameField.requestFocus();
					return;
				}
				
				int w = (int)makeSpinnerX.getValue();
				int h = (int)makeSpinnerY.getValue();
				String data = "";
				for(ArrayList<JPanel> list : cellList) {
					for(JPanel panel : list) {
						data += (panel.getBackground() == Color.BLACK) ? '1' :'0';
					}
				}
				
				PuzzleVO vo = new PuzzleVO();
				vo.setWidth(w);
				vo.setHeight(h);
				vo.setPuzzleData(data);
				vo.setPuzzleName(name);
				vo.setUserKey(currentUser.getPk());
				
				int res = dao.insertPuzzle(vo);
				if(res > 0) {
					Util.alert("퍼즐등록에 성공했습니다. 퍼즐목록으로 이동합니다.");
					changePage("main");
				}
				else {
					Util.alert("퍼즐등록에 실패하였습니다.");
				}
			}
		});
	}
	
	//퍼즐 플레이 페이지
	void initPlayPage() {
		JPanel panelPuzzle = new JPanel();
		getContentPane().add(panelPuzzle, "play");
		panelPuzzle.setLayout(null);

		JPanel panel = new JPanel(new BorderLayout());
		panel.setBounds(0, 0, 784, 761);
		JPanel centerWrap = new JPanel(new GridBagLayout());
		
		panel.add(centerWrap, BorderLayout.CENTER);
		
		playCenterPanel = new JPanel();
		playCenterPanel.setLayout(null);
		centerWrap.add(playCenterPanel);
		
		playLeftPanel = new JPanel();
		playLeftPanel.setLayout(null);
		playTopPanel = new JPanel();
		playTopPanel.setLayout(null);
		playCellPanel = new JPanel();
		playCenterPanel.add(playLeftPanel);
		playCenterPanel.add(playTopPanel);
		playCenterPanel.add(playCellPanel);
		
		panelPuzzle.add(panel);

		JPanel panel2 = new JPanel();
		panel2.setBounds(784, 0, 200, 761);
		panel2.setAlignmentX(Component.RIGHT_ALIGNMENT);
		panel2.setBackground(new Color(4, 106, 173));
		panelPuzzle.add(panel2);
		panel2.setLayout(null);
		
		JButton btnBack = new JButton("메인으로");
		btnBack.setBounds(18, 697, 170, 40);
		panel2.add(btnBack);
		
		JLabel lblNewLabel_4 = new JLabel("퍼즐플레이");
		lblNewLabel_4.setFont(new Font("바탕", Font.PLAIN, 30));
		lblNewLabel_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_4.setForeground(SystemColor.text);
		lblNewLabel_4.setBounds(12, 62, 176, 42);
		panel2.add(lblNewLabel_4);
		
		JButton btnRank = new JButton("랭킹보기");
		btnRank.setBounds(18, 606, 170, 40);
		panel2.add(btnRank);
		
		JLabel lblNewLabel_5 = new JLabel("퍼즐 이름");
		lblNewLabel_5.setForeground(Color.WHITE);
		lblNewLabel_5.setFont(new Font("맑은 고딕", Font.BOLD, 18));
		lblNewLabel_5.setBounds(18, 199, 139, 21);
		panel2.add(lblNewLabel_5);
		
		playPuzzleName = new JLabel("퍼즐명");
		playPuzzleName.setForeground(Color.WHITE);
		playPuzzleName.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
		playPuzzleName.setBounds(18, 233, 155, 21);
		panel2.add(playPuzzleName);

		JLabel lblNewLabel_8 = new JLabel("좌클릭: 검정 칠하기");
		lblNewLabel_8.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
		lblNewLabel_8.setForeground(Color.WHITE);
		lblNewLabel_8.setBounds(17, 293, 149, 15);
		panel2.add(lblNewLabel_8);
		
		JLabel lblNewLabel_9 = new JLabel("우클릭: 흰색 / X / ? 표시");
		lblNewLabel_9.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
		lblNewLabel_9.setForeground(Color.WHITE);
		lblNewLabel_9.setBounds(17, 326, 165, 15);
		panel2.add(lblNewLabel_9);
		
		JLabel lblNewLabel_3 = new JLabel("플레이시간");
		lblNewLabel_3.setFont(new Font("맑은 고딕", Font.BOLD, 14));
		lblNewLabel_3.setForeground(new Color(255, 255, 255));
		lblNewLabel_3.setBounds(18, 373, 112, 20);
		panel2.add(lblNewLabel_3);
		
		playTimeLabel = new JLabel("플레이시간");
		playTimeLabel.setForeground(Color.WHITE);
		playTimeLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
		playTimeLabel.setBounds(18, 403, 112, 20);
		panel2.add(playTimeLabel);
		
		JButton btnRestart = new JButton("다시시작");
		btnRestart.setBounds(18, 556, 170, 40);
		panel2.add(btnRestart);

		btnRestart.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				gameTimer.stop();
				changePage("play");
			}
		});

		btnRank.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				changePage("rank");
			}
		});

		btnBack.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				changePage("main");
			}
		});

		gameTimer = new Timer(100, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int timeDiff = (int)((System.nanoTime() - startTime) / 1_000_000_000); //초
				int m = timeDiff / 60;
				int s = timeDiff % 60;
				
				playTimeLabel.setText(String.format("%02d:%02d", m, s));
			}
		});
	}
	
	//랭킹 페이지
	void initRankPage() {
		JPanel panelList = new JPanel();
		getContentPane().add(panelList, "rank");
		panelList.setLayout(null);
		
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.setBounds(0, 0, 784, 761);
		panelList.add(scrollPane);
		
		rankTable = new JTable();
		scrollPane.setViewportView(rankTable);
		
		JPanel panel2 = new JPanel();
		panel2.setBounds(784, 0, 200, 761);
		panel2.setAlignmentX(Component.RIGHT_ALIGNMENT);
		panel2.setBackground(new Color(4, 106, 173));
		panelList.add(panel2);
		panel2.setLayout(null);
		
		JButton btnBack = new JButton("이전으로");
		btnBack.setBounds(18, 697, 170, 40);
		panel2.add(btnBack);
		
		JLabel lblNewLabel_4 = new JLabel("랭킹보기");
		lblNewLabel_4.setFont(new Font("바탕", Font.PLAIN, 30));
		lblNewLabel_4.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_4.setForeground(SystemColor.text);
		lblNewLabel_4.setBounds(12, 62, 176, 42);
		panel2.add(lblNewLabel_4);
		
		JLabel lblNewLabel_10 = new JLabel("당신의 랭킹");
		lblNewLabel_10.setForeground(new Color(255, 255, 255));
		lblNewLabel_10.setFont(new Font("맑은 고딕", Font.BOLD, 18));
		lblNewLabel_10.setBounds(18, 323, 139, 21);
		panel2.add(lblNewLabel_10);
		
		rankYourRank = new JLabel("55");
		rankYourRank.setHorizontalAlignment(SwingConstants.CENTER);
		rankYourRank.setForeground(Color.WHITE);
		rankYourRank.setFont(new Font("맑은 고딕", Font.PLAIN, 40));
		rankYourRank.setBounds(46, 353, 111, 42);
		panel2.add(rankYourRank);
		
		JLabel lblNewLabel_11 = new JLabel("퍼즐 이름");
		lblNewLabel_11.setForeground(Color.WHITE);
		lblNewLabel_11.setFont(new Font("맑은 고딕", Font.BOLD, 18));
		lblNewLabel_11.setBounds(18, 199, 139, 21);
		panel2.add(lblNewLabel_11);
		
		rankPuzzleName = new JLabel("퍼즐명");
		rankPuzzleName.setForeground(Color.WHITE);
		rankPuzzleName.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
		rankPuzzleName.setBounds(18, 233, 155, 21);
		panel2.add(rankPuzzleName);
		
		rankTableModel = new DefaultTableModel(new Object[][] {}, new String[] {"랭크", "닉네임", "플레이시간"}) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		rankTable.setModel(rankTableModel);
		rankTable.getTableHeader().setReorderingAllowed(false);
		
		DefaultTableCellRenderer dtcr = new DefaultTableCellRenderer();
		dtcr.setHorizontalAlignment(SwingConstants.CENTER);
		TableColumnModel tcm = rankTable.getColumnModel();
		
		//전체셀 가운데 정렬..
		for(int i=0; i<tcm.getColumnCount(); i++) {
			tcm.getColumn(i).setCellRenderer(dtcr);
		}
		
		rankTable.setFont(new Font("맑은 고딕", Font.PLAIN, 20)); // 폰트 크기 16
		rankTable.setRowHeight(30); // 행 높이도 조정해야 글자가 잘 보임

    // 2. 헤더 폰트 변경
    JTableHeader header = rankTable.getTableHeader();
    header.setFont(new Font("맑은 고딕", Font.BOLD, 25));
    

		btnBack.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				changePage("play");
			}
		});
	}

	void loadPuzzleList() {
		mainPuzzleList.removeAll();

		ArrayList<PuzzleVO> vos = dao.getPuzzleList();
		mainPuzzleList.setPreferredSize(new Dimension(Integer.MAX_VALUE, vos.size() * 60));
		for(PuzzleVO vo : vos) {
			JPanel template = new JPanel();
			mainPuzzleList.add(template);
			template.setLayout(null);
			template.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
			
			JPanel puzzleItem = new JPanel();
			puzzleItem.setBorder(new SoftBevelBorder(BevelBorder.RAISED, null, null, null, null));
			puzzleItem.setBackground(new Color(30, 144, 255));
			puzzleItem.setBounds(5, 3, 755, 55);
			template.add(puzzleItem);
			puzzleItem.setLayout(null);
			
			JLabel lblTitle = new JLabel(vo.getPuzzleName());
			lblTitle.setForeground(new Color(255, 255, 255));
			lblTitle.setFont(new Font("맑은 고딕", Font.BOLD, 20));
			lblTitle.setBounds(26, 10, 563, 35);
			puzzleItem.add(lblTitle);
			
			JLabel lblSize = new JLabel(vo.getWidth() + " x " + vo.getHeight());
			lblSize.setHorizontalAlignment(SwingConstants.RIGHT);
			lblSize.setForeground(new Color(255, 255, 255));
			lblSize.setFont(new Font("맑은 고딕", Font.BOLD, 12));
			lblSize.setBounds(686, 10, 57, 15);
			puzzleItem.add(lblSize);
			
			JLabel lblMaker = new JLabel(vo.getNick() + " 제작");
			lblMaker.setHorizontalAlignment(SwingConstants.RIGHT);
			lblMaker.setForeground(Color.WHITE);
			lblMaker.setFont(new Font("맑은 고딕", Font.BOLD, 14));
			lblMaker.setBounds(624, 30, 119, 15);
			puzzleItem.add(lblMaker);
			
			puzzleItem.addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent e) {
					puzzle = vo;
					changePage("play");
				}
			});
		}
		
		mainPuzzleList.revalidate();
		mainPuzzleList.repaint();
	}
	
	void changePage(String page) {
		((CardLayout)getContentPane().getLayout()).show(getContentPane(), page);
		switch(page) {
			case "login":
				currentUser = null;
				for(var field : loginInputList) {
					field.setText(null);
				}
				TabFocusOrder.setOrder(this, loginTabOrder);
				loginTabOrder.get(0).requestFocus();
				break;
			case "signUp":
				for(var field : signUpInputList) {
					field.setText(null);
				}
				TabFocusOrder.setOrder(this, signUpTabOrder);
				signUpTabOrder.get(0).requestFocus();
				break;
			case "main":
				gameTimer.stop();
				mainNickLabel.setText(currentUser.getNick());
				loadPuzzleList();
				break;
			case "make":
				puzzle = null;
				for(var field : makeInputList) {
					field.setText(null);
				}
				makeSpinnerX.setValue(10);
				makeSpinnerY.setValue(10);
				resizeMakePuzzle(10, 10);
				for(ArrayList<JPanel> list : cellList) {
					for(JPanel cell : list) {
						cell.setBackground(Color.WHITE);
						cell.putClientProperty("value", 0);
						((JLabel)cell.getComponent(0)).setIcon(null);
					}
				}
				TabFocusOrder.setOrder(this, makeTabOrder);
				makeTabOrder.get(0).requestFocus();
				break;
			case "rank":
				gameTimer.stop();
				rankPuzzleName.setText(puzzle.getPuzzleName());
				rankTableModel.setRowCount(0);
				int myRank = 0;
				ArrayList<RankVO> vos = dao.getRankList(puzzle.getPk());
				int rank = 1;
				for(RankVO vo : vos) {
					if(vo.getUserKey() == currentUser.getPk()) {
						myRank = rank;
					}
					rankTableModel.addRow(new Object[] {
						rank,
						vo.getNick(),
						String.format("%.3f초", vo.getDurationMilli() / 1000.0) 
					});
					++rank;
				}
				rankYourRank.setText(myRank == 0 ? "없음" : Integer.toString(myRank));
				break;
			case "play":
				loadPuzzle();
				playPuzzleName.setText(puzzle.getPuzzleName());
				
				int x = 0;
				int y = 0;
				for(var list : xCountList) {
					x = Math.max(x, list.size());
				}
				for(var list : yCountList) {
					y = Math.max(y, list.size());
				}
				Dimension leftSize = new Dimension(x * CELL_SIZE.width, xCountList.size() * CELL_SIZE.height);
				Dimension topSize = new Dimension(yCountList.size() * CELL_SIZE.width, y * CELL_SIZE.height);
				Dimension cellPanelSize = new Dimension(puzzle.getWidth() * CELL_SIZE.width, puzzle.getHeight() * CELL_SIZE.height);
				Dimension size = new Dimension(leftSize.width + cellPanelSize.width, topSize.height + cellPanelSize.height);
				
				playLeftPanel.setPreferredSize(leftSize);
				playLeftPanel.setMaximumSize(leftSize);
				playLeftPanel.removeAll();
				
				playTopPanel.setPreferredSize(topSize);
				playTopPanel.setMaximumSize(topSize);
				playTopPanel.removeAll();
				
				playCellPanel.setPreferredSize(cellPanelSize);
				playCellPanel.setMaximumSize(cellPanelSize);
				playCellPanel.setLayout(new GridLayout(puzzle.getHeight(), puzzle.getWidth()));
				playCellPanel.removeAll();
				
				playCenterPanel.setPreferredSize(size);
				playCenterPanel.setMaximumSize(size);
				playLeftPanel.setBounds(0, topSize.height, leftSize.width, leftSize.height);
				playTopPanel.setBounds(leftSize.width, 0, topSize.width, topSize.height);
				playCellPanel.setBounds(leftSize.width, topSize.height, cellPanelSize.width, cellPanelSize.height);
				
				fitCellList(puzzle.getWidth(), puzzle.getHeight());
				for(ArrayList<JPanel> list : cellList) {
					for(JPanel cell : list) {
						cell.setBackground(Color.WHITE);
						cell.putClientProperty("value", 0);
						((JLabel)cell.getComponent(0)).setIcon(null);
						playCellPanel.add(cell);
					}
				}

				
				Font lblFont = new Font("맑은 고딕", Font.BOLD, 16);
				MatteBorder border = new MatteBorder(1, 0, 1, 0, Color.BLACK);
				y = 0;
				for(var list : xCountList) {
					x = leftSize.width - CELL_SIZE.width;
					for(int i = list.size(); --i >= 0;) {
						JLabel label = new JLabel(list.get(i).toString());
						label.setHorizontalAlignment(SwingConstants.CENTER);
						label.setVerticalAlignment(SwingConstants.CENTER);
						label.setBounds(x, y, CELL_SIZE.width + 1, CELL_SIZE.height + 1);
						label.setFont(lblFont);
						label.setBorder(border);
						playLeftPanel.add(label);
						x -= CELL_SIZE.width;
					}
					y += CELL_SIZE.height;
				}
				
				border = new MatteBorder(0, 1, 0, 1, Color.BLACK);
				x = 0;
				for(var list : yCountList) {
					y = topSize.height - CELL_SIZE.height;
					for(int i = list.size(); --i >= 0;) {
						JLabel label = new JLabel(list.get(i).toString());
						label.setHorizontalAlignment(SwingConstants.CENTER);
						label.setVerticalAlignment(SwingConstants.CENTER);
						label.setBounds(x, y, CELL_SIZE.width + 1, CELL_SIZE.height + 1);
						label.setFont(lblFont);
						label.setBorder(border);
						playTopPanel.add(label);
						y -= CELL_SIZE.height;
					}
					x += CELL_SIZE.width;
				}
				
				playCenterPanel.revalidate();
				playCenterPanel.repaint();
				
				startTime = System.nanoTime();
				gameTimer.start();
				break;
		}
	}
	
	void fitCellList(int x, int y) {
		//축소
		while(cellList.size() > y) {
			cellList.remove(cellList.size() - 1);
		}
		//확장
		while(cellList.size() < y) {
			cellList.add(new ArrayList<>());
		}
		
		for(ArrayList<JPanel> list : cellList) {
			//축소
			while(list.size() > x) {
				list.remove(list.size() - 1);
			}
			//확장
			while(list.size() < x) {
				JPanel cell = new JPanel();
				cell.setLayout(null);
				cell.setBackground(Color.WHITE);
				cell.setPreferredSize(CELL_SIZE);
				cell.setMaximumSize(CELL_SIZE);
				cell.putClientProperty("value", 0);
				cell.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
				cell.addMouseListener(cellTouchListener);
				JLabel label = new JLabel();
				label.setText(null);
				label.setPreferredSize(CELL_SIZE);
				label.setMaximumSize(CELL_SIZE);
				label.setBounds(1, 1, CELL_SIZE.width - 2, CELL_SIZE.height - 2);
				cell.add(label);
				list.add(cell);
			}
		}
	}
	
	void resizeMakePuzzle(int x, int y) {
		Dimension size = new Dimension(x * CELL_SIZE.width, y * CELL_SIZE.height);
		
		makeCenterPanel.setPreferredSize(size);
		makeCenterPanel.setMaximumSize(size);
		makeCenterPanel.setLayout(new GridLayout(y, x));
		makeCenterPanel.removeAll();
		
		fitCellList(x, y);
		for(ArrayList<JPanel> list : cellList) {
			for(JPanel cell : list) {
				makeCenterPanel.add(cell);
			}
		}
		
		makeCenterPanel.revalidate();
		makeCenterPanel.repaint();
	}
	
	void loadPuzzle() {
		int width = puzzle.getWidth();
		int height = puzzle.getHeight();
		xCountList.clear();
		yCountList.clear();
		for(int y = 0; y < height; ++y) {
			var list = new ArrayList<Integer>();
			int count = 0;
			boolean on = false;
			for(int x = 0; x < width; ++x) { //연속된 갯수 세기
				if(getCell(x, y)) {
					on = true;
					++count;
				}
				else if(on){
					on = false;
					list.add(count);
					count = 0;
				}
			}
			if(count > 0) {
				list.add(count);
			}
			xCountList.add(list);
		}
		for(int x = 0; x < width; ++x) {
			var list = new ArrayList<Integer>();
			int count = 0;
			boolean on = false;
			for(int y = 0; y < height; ++y) { //연속된 갯수 세기
				if(getCell(x, y)) {
					on = true;
					++count;
				}
				else if(on){
					on = false;
					list.add(count);
					count = 0;
				}
			}
			if(count > 0) {
				list.add(count);
			}
			yCountList.add(list);
		}
	}
	
	void clearCheck() {
		int y = 0;
		for(ArrayList<JPanel> list : cellList) {
			int x = 0;
			for(JPanel panel : list) {
				if(getCell(x++, y) != (panel.getBackground() == Color.BLACK)) {
					return;
				}
			}
			++y;
		}
		
		gameTimer.stop();

		int timeDiff = (int)((System.nanoTime() - startTime) / 1_000_000); // 밀리초
		int m = timeDiff / 1000 / 60;
		int s = timeDiff / 1000 % 60;
		
		playTimeLabel.setText(String.format("%02d:%02d", m, s));
		Util.alert("게임 클리어!!!");
		
		RankVO vo = dao.getRank(puzzle.getPk(), currentUser.getPk());
		if(vo == null) {
			vo = new RankVO();
			vo.setPuzzleKey(puzzle.getPk());
			vo.setUserKey(currentUser.getPk());
			vo.setDurationMilli(timeDiff);
			dao.insertRank(vo);
			return;
		}
		else if(timeDiff < vo.getDurationMilli()){
			vo.setDurationMilli(timeDiff);
			dao.updateRank(vo);
		}
	}
	
	boolean getCell(int x, int y) {
		return puzzle.getPuzzleData().charAt(y * puzzle.getWidth() + x) == '1';
	}
	
	public static void main(String[] args) {
		new Nonogram();
	}
}
