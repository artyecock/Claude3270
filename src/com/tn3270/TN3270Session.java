package com.tn3270;

import static com.tn3270.constants.ProtocolConstants.AID_CLEAR;
import static com.tn3270.constants.ProtocolConstants.AID_ENTER;
import static com.tn3270.constants.ProtocolConstants.AID_PA1;
import static com.tn3270.constants.ProtocolConstants.AID_PA2;
import static com.tn3270.constants.ProtocolConstants.AID_PA3;
import static com.tn3270.constants.ProtocolConstants.AID_PF1;
import static com.tn3270.constants.ProtocolConstants.AID_PF9;
import static com.tn3270.constants.ProtocolConstants.AID_PF10;
import static com.tn3270.constants.ProtocolConstants.AID_PF12;
import static com.tn3270.constants.ProtocolConstants.AID_PF13;
import static com.tn3270.constants.ProtocolConstants.AID_PF19;
import static com.tn3270.constants.ProtocolConstants.AID_PF20;
import static com.tn3270.constants.ProtocolConstants.AID_PF24;
import static com.tn3270.constants.ProtocolConstants.AID_SYSREQ;
import static com.tn3270.constants.ProtocolConstants.PF_AID;
import static com.tn3270.constants.ProtocolConstants.AID_STRUCTURED_FIELD;
import static com.tn3270.constants.ProtocolConstants.ATTR_CHAR_SET;
import static com.tn3270.constants.ProtocolConstants.ATTR_FIELD;
import static com.tn3270.constants.ProtocolConstants.ATTR_FOREGROUND;
import static com.tn3270.constants.ProtocolConstants.ATTR_HIGHLIGHTING;
import static com.tn3270.constants.ProtocolConstants.CHARSET_APL;
import static com.tn3270.constants.ProtocolConstants.CMD_ERASE_ALL_UNPROTECTED_0F;
import static com.tn3270.constants.ProtocolConstants.CMD_ERASE_ALL_UNPROTECTED_6F;
import static com.tn3270.constants.ProtocolConstants.CMD_ERASE_WRITE_05;
import static com.tn3270.constants.ProtocolConstants.CMD_ERASE_WRITE_ALTERNATE_0D;
import static com.tn3270.constants.ProtocolConstants.CMD_ERASE_WRITE_ALTERNATE_7E;
import static com.tn3270.constants.ProtocolConstants.CMD_ERASE_WRITE_F5;
import static com.tn3270.constants.ProtocolConstants.CMD_READ_BUFFER_02;
import static com.tn3270.constants.ProtocolConstants.CMD_READ_BUFFER_F2;
import static com.tn3270.constants.ProtocolConstants.CMD_READ_MODIFIED_06;
import static com.tn3270.constants.ProtocolConstants.CMD_READ_MODIFIED_F6;
import static com.tn3270.constants.ProtocolConstants.CMD_READ_MODIFIED_06;
import static com.tn3270.constants.ProtocolConstants.CMD_READ_MODIFIED_ALL_6E;
import static com.tn3270.constants.ProtocolConstants.CMD_WRITE_01;
import static com.tn3270.constants.ProtocolConstants.CMD_WRITE_F1;
import static com.tn3270.constants.ProtocolConstants.CMD_WSF_11;
import static com.tn3270.constants.ProtocolConstants.CMD_WSF_F3;
import static com.tn3270.constants.ProtocolConstants.DC_CLOSE;
import static com.tn3270.constants.ProtocolConstants.DC_GET;
import static com.tn3270.constants.ProtocolConstants.DC_INSERT;
import static com.tn3270.constants.ProtocolConstants.DC_OPEN;
import static com.tn3270.constants.ProtocolConstants.DC_SET_CURSOR;
import static com.tn3270.constants.ProtocolConstants.ORDER_EUA;
import static com.tn3270.constants.ProtocolConstants.ORDER_GE;
import static com.tn3270.constants.ProtocolConstants.ORDER_IC;
import static com.tn3270.constants.ProtocolConstants.ORDER_PT;
import static com.tn3270.constants.ProtocolConstants.ORDER_RA;
import static com.tn3270.constants.ProtocolConstants.ORDER_SA;
import static com.tn3270.constants.ProtocolConstants.ORDER_MF;
import static com.tn3270.constants.ProtocolConstants.ORDER_SBA;
import static com.tn3270.constants.ProtocolConstants.ORDER_SF;
import static com.tn3270.constants.ProtocolConstants.ORDER_SFE;
import static com.tn3270.constants.ProtocolConstants.RESP_NEGATIVE;
import static com.tn3270.constants.ProtocolConstants.RESP_POSITIVE;
import static com.tn3270.constants.ProtocolConstants.SFID_DATA_CHAIN;
import static com.tn3270.constants.ProtocolConstants.WCC_ALARM;
import static com.tn3270.constants.ProtocolConstants.WCC_RESET;
import static com.tn3270.constants.ProtocolConstants.WCC_RESET_MDT;
import static com.tn3270.constants.TelnetConstants.DO;
import static com.tn3270.constants.TelnetConstants.DONT;
import static com.tn3270.constants.TelnetConstants.EOR;
import static com.tn3270.constants.TelnetConstants.IAC;
import static com.tn3270.constants.TelnetConstants.OPT_BINARY;
import static com.tn3270.constants.TelnetConstants.OPT_EOR;
import static com.tn3270.constants.TelnetConstants.OPT_TERMINAL_TYPE;
import static com.tn3270.constants.TelnetConstants.OPT_TN3270E;
import static com.tn3270.constants.TelnetConstants.SB;
import static com.tn3270.constants.TelnetConstants.SE;
import static com.tn3270.constants.TelnetConstants.TN3270E_DT_3270_DATA;
import static com.tn3270.constants.TelnetConstants.TN3270E_OP_CONNECT;
import static com.tn3270.constants.TelnetConstants.TN3270E_OP_DEVICE_TYPE;
import static com.tn3270.constants.TelnetConstants.TN3270E_OP_FUNCTIONS;
import static com.tn3270.constants.TelnetConstants.TN3270E_OP_IS;
import static com.tn3270.constants.TelnetConstants.TN3270E_OP_REQUEST;
import static com.tn3270.constants.TelnetConstants.TN3270E_OP_SEND;
import static com.tn3270.constants.TelnetConstants.WILL;
import static com.tn3270.constants.TelnetConstants.WONT;
import static com.tn3270.util.EBCDIC.ADDRESS_TABLE;
import static com.tn3270.util.EBCDIC.ASCII_TO_EBCDIC;
import static com.tn3270.util.EBCDIC.EBCDIC_TO_APL;
import static com.tn3270.util.EBCDIC.EBCDIC_TO_ASCII;

import com.tn3270.util.LoggerSetup;
import com.tn3270.debug.DataStreamDebugger;
import com.tn3270.debug.StreamRecorder;
import com.tn3270.debug.ScrollBackManager;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GraphicsConfiguration;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.HierarchyEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.SwingConstants;
import javax.swing.DefaultComboBoxModel;

import com.tn3270.ai.AIManager;
import com.tn3270.model.ScreenModel;
import com.tn3270.ui.StatusBar;
import com.tn3270.ui.TerminalPanel;
import com.tn3270.ui.dialogs.KeyboardSettingsDialog;

public class TN3270Session extends JPanel implements KeyListener {
	private static final Logger logger = LoggerSetup.getLogger(TN3270Session.class);

	private static final String COLORS_FILE = System.getProperty("user.home") + File.separator + ".tn3270colors";
	private static final String DEFAULT_SCHEME_FILE = System.getProperty("user.home") + File.separator
			+ ".tn3270default";

	public interface MemoryTransferCallback {
		void onDownloadComplete(byte[] content); // UPDATED: byte[] instead of String

		void onUploadComplete();

		void onError(String message);
	}

	private static final Map<String, Dimension> MODELS = new HashMap<>();
	static {
		MODELS.put("3278-2", new Dimension(80, 24));
		MODELS.put("3278-3", new Dimension(80, 32));
		MODELS.put("3278-4", new Dimension(80, 43));
		MODELS.put("3278-5", new Dimension(132, 27));
		MODELS.put("3279-2", new Dimension(80, 24));
		MODELS.put("3279-3", new Dimension(80, 32));
		MODELS.put("3290", new Dimension(160, 62));
	}

	private static final int STATE_DATA = 0;
	private static final int STATE_IAC = 1;
	private static final int STATE_SB = 2;
	private static final int STATE_WILL = 3;
	private static final int STATE_WONT = 4;
	private static final int STATE_DO = 5;
	private static final int STATE_DONT = 6;

	private static final byte SFID_SET_REPLY_MODE = (byte) 0x09;
	
    private boolean scsCtlCodes = false;
    private boolean bindImage = false;
    private boolean sysreq = false;
    private boolean dataStreamCtl = false;
    private boolean responses = false;

	private enum FileTransferState {
		IDLE, OPEN_SENT, TRANSFER_IN_PROGRESS, CLOSE_SENT, ERROR
	}

	private enum FileTransferDirection {
		UPLOAD, DOWNLOAD
	}

	public enum HostType {
		TSO, CMS, LINUX
	}

	// AI Service Constants
	private static final int SFID_DEST_ORIGIN = 0x0F;
	private static final int AI_SERVICE_ID = 0x00AE; // Matches the ID in sendQueryResponse

	private enum ReplyMode {
		FIELD, EXTENDED_FIELD, CHARACTER
	}

	private static final Map<String, ColorScheme> COLOR_SCHEMES = new HashMap<>();

	public static class ColorScheme implements Serializable {
		private static final long serialVersionUID = 1L;

		Color background, defaultFg, cursor;
		Color[] colors;

		ColorScheme(Color bg, Color defaultFg, Color cursor, Color[] colors) {
			this.background = bg;
			this.defaultFg = defaultFg;
			this.cursor = cursor;
			this.colors = colors;
		}
	}

	static {
		// 1. Classic
		COLOR_SCHEMES.put("Green on Black (Classic)",
				new ColorScheme(Color.BLACK, Color.GREEN, Color.WHITE, new Color[] { Color.BLACK, Color.BLUE, Color.RED,
						Color.MAGENTA, Color.GREEN, Color.CYAN, Color.YELLOW, Color.WHITE }));

		// 2. White on Black (Monochrome Enforced)
		COLOR_SCHEMES.put("White on Black",
				new ColorScheme(Color.BLACK, Color.WHITE, new Color(255, 255, 0),
						new Color[] { Color.BLACK, new Color(200, 200, 200), // 1 Blue -> Dim White
								Color.WHITE, // 2 Red -> White
								Color.WHITE, // 3 Pink -> White
								Color.WHITE, // 4 Green -> White
								Color.WHITE, // 5 Turquoise -> White
								Color.WHITE, // 6 Yellow -> White
								Color.WHITE // 7 White -> White
						}));

		// 3. Amber on Black (Monochrome Enforced)
		Color amber = new Color(255, 176, 0);
		Color dimAmber = new Color(180, 130, 0);
		COLOR_SCHEMES.put("Amber on Black",
				new ColorScheme(Color.BLACK, amber, new Color(255, 200, 50), new Color[] { Color.BLACK, dimAmber, // 1
																													// Blue
																													// ->
																													// Dim
																													// Amber
						amber, // 2 Red -> Amber
						amber, // 3 Pink -> Amber
						amber, // 4 Green -> Amber
						amber, // 5 Turquoise -> Amber
						amber, // 6 Yellow -> Amber
						amber // 7 White -> Amber
				}));

		// 4. Green on Dark Green
		COLOR_SCHEMES.put("Green on Dark Green",
				new ColorScheme(new Color(0, 40, 0), new Color(51, 255, 51), new Color(102, 255, 102),
						new Color[] { new Color(0, 40, 0), new Color(0, 128, 128), new Color(0, 200, 0),
								new Color(102, 255, 102), new Color(51, 255, 51), new Color(153, 255, 153),
								new Color(204, 255, 204), new Color(230, 255, 230) }));

		// 5. IBM Blue
		COLOR_SCHEMES.put("IBM 3270 Blue",
				new ColorScheme(new Color(0, 0, 64), new Color(0, 255, 0), Color.WHITE,
						new Color[] { new Color(0, 0, 64), new Color(85, 170, 255), new Color(255, 85, 85),
								new Color(255, 85, 255), new Color(0, 255, 0), new Color(85, 255, 255),
								new Color(255, 255, 85), Color.WHITE }));

		// 6. Solarized
		COLOR_SCHEMES.put("Solarized Dark",
				new ColorScheme(new Color(0, 43, 54), new Color(131, 148, 150), new Color(147, 161, 161),
						new Color[] { new Color(0, 43, 54), new Color(38, 139, 210), new Color(220, 50, 47),
								new Color(211, 54, 130), new Color(133, 153, 0), new Color(42, 161, 152),
								new Color(181, 137, 0), new Color(238, 232, 213) }));

		// 7. Modern Vibrant (Custom Palette for high visibility on Black)
		// Includes "Easter Egg" Pink and "Sky" Blue
		COLOR_SCHEMES.put("Modern Vibrant", new ColorScheme(Color.BLACK, new Color(100, 230, 120), Color.WHITE, // BG,
																												// Default
																												// FG
																												// (Green),
																												// Cursor
				new Color[] { Color.BLACK, // 0: N/A
						new Color(50, 150, 255), // 1: Blue (Sky Blue)
						new Color(255, 100, 100), // 2: Red (Soft Salmon)
						new Color(255, 150, 210), // 3: Pink (Easter Egg / Carnation)
						new Color(100, 230, 120), // 4: Green (Spring Green)
						new Color(80, 220, 255), // 5: Turquoise (Soft Cyan)
						new Color(255, 235, 120), // 6: Yellow (Soft Gold)
						Color.WHITE // 7: White
				}));

		// NEW: Load custom user schemes from disk
		loadCustomSchemes();
	}

	@SuppressWarnings("unchecked")
	private static void loadCustomSchemes() {
		File f = new File(COLORS_FILE);
		if (f.exists()) {
			try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
				Map<String, ColorScheme> custom = (Map<String, ColorScheme>) ois.readObject();
				COLOR_SCHEMES.putAll(custom);
			} catch (Exception e) {
				System.err.println("Error loading custom colors: " + e.getMessage());
			}
		}
	}

	private ScreenModel screenModel;
	public TerminalPanel terminalPanel;
	// FIX: Promote scrollPane to class level so we can change viewport color
	private JScrollPane scrollPane;
	private ComponentAdapter resizeListener;
	// NEW: Control Flag for Auto-Fit Behavior
	// False = Manual Mode (Scrollbars appear on shrink, Black bars on grow)
	// True = Tile Mode (Font scales to fit window)
	private boolean autoFitOnResize = false;
	private StatusBar statusBar;
	private Timer blinkTimer;
	private Frame parentFrame;

	private Socket socket;
	private InputStream input;
	private OutputStream output;

	// NEW: Memory Transfer State
	private boolean isMemoryTransfer = false;
	private byte[] memoryUploadData; // Source for AI -> Host
	private ByteArrayOutputStream memoryDownloadBuffer; // Sink for Host -> AI
	private MemoryTransferCallback transferCallback;

	private volatile boolean connected = false;
	private Thread readerThread;
	private boolean useTLS = false;
	private String requestedLuName = "";
	private String currentHost = "";
	private int currentPort = 23;
	private String modelName = "3279-3";

	public boolean insertMode = false;
	public volatile boolean keyboardLocked = false;
	private volatile boolean programCheckLatched = false;
	private volatile DataStreamException lastDataStreamError;

	/** A parser-detected 3270 data-stream error. progCode is zero when IBM's
	 * documented PROG 750-755 definitions do not unambiguously cover it. */
	private static final class DataStreamException extends RuntimeException {
		private static final long serialVersionUID = 1L;
		final int progCode;
		final String reason;
		final int order;
		final int streamOffset;
		final int offendingValue;

		DataStreamException(int progCode, String reason, int order, int streamOffset, int offendingValue) {
			super(reason);
			this.progCode = progCode;
			this.reason = reason;
			this.order = order;
			this.streamOffset = streamOffset;
			this.offendingValue = offendingValue;
		}
	}

	private int lastAID = AID_ENTER;
	private boolean tn3270eMode = false;
	private boolean tn3270eAttempted = false;
	private int replyModeFlags = 0;
	private ReplyMode currentReplyMode = ReplyMode.FIELD;
	
	private boolean supportsResponses = false;
	private boolean supportsBindImage = false;
	private int outboundSequenceNumber = 0;

	// Data stream type constants for TN3270E
	public static final int DT_3270_DATA    = 0x00;
	public static final int DT_SCS_DATA     = 0x01;
	public static final int DT_RESPONSE     = 0x02;
	public static final int DT_BIND_IMAGE   = 0x03;
	public static final int DT_NVT_DATA     = 0x04;
	public static final int DT_SSCP_LU_DATA = 0x05;

	// File Transfer
	private FileTransferState ftState = FileTransferState.IDLE;
	private FileTransferDirection ftDirection = FileTransferDirection.DOWNLOAD;
	private int blockSequence = 0;
	private long transferredBytes = 0;
	private InputStream uploadStream;
	private OutputStream downloadStream;
	private File currentFile;
	private String currentFilename = null;
	private boolean ftIsText = true;
	private boolean ftIsMessage = false;
	private boolean ftHadSuccessfulTransfer = false;
	private boolean pendingCR = false;
	private HostType hostType = HostType.CMS;
	private final Object keyboardLockMonitor = new Object();

	// UI Dialogs
	private JDialog progressDialog;
	private JProgressBar transferProgressBar;
	private JLabel progressLabel, transferStatusLabel;
	private JButton cancelTransferButton;

	private boolean enableSound = true;
	private boolean autoAdvance = true;

	private DataStreamDebugger dataStreamDebugger;
	private ScrollBackManager scrollBackManager;
	// Always-on, bounded recorder of inbound/outbound 3270 streams (independent of debug mode).
	private final StreamRecorder streamRecorder = new StreamRecorder(64);

	private boolean scrollMode = false;

	private boolean isProgrammaticResize = false;

	public enum CursorStyle {
		BLOCK("Block"), UNDERSCORE("Underscore"), I_BEAM("I-Beam");

		private String label;

		CursorStyle(String l) {
			this.label = l;
		}

		@Override
		public String toString() {
			return label;
		}
	}

	private CursorStyle cursorStyle = CursorStyle.BLOCK;

	private Map<Integer, KeyMapping> keyMap = new HashMap<>();
	private Map<Character, Character> inputCharMap = new HashMap<>();
	private static final String KEYMAP_FILE = System.getProperty("user.home") + File.separator + ".tn3270keymap";

	// Scroll-back key configuration — stored as 3270 AID values, NOT KeyEvent
	// codes.
	// Defaults: PF19 (0xC7) and PF20 (0xC8) — rarely used by host applications.
	private int scrollBackAid = AID_PF19; // 0xC7
	private int scrollForwardAid = AID_PF20; // 0xC8

	public static class KeyMapping implements Serializable {
		private static final long serialVersionUID = 1L;
		public char character;
		public Integer aid;
		public String description;

		public KeyMapping(char c, String d) {
			this.character = c;
			this.description = d;
		}

		public KeyMapping(int a, String d) {
			this.aid = a;
			this.description = d;
		}
	}

	public TN3270Session(String modelName) {
		this(modelName, null);
	}

	public TN3270Session(String modelName, Frame parent) {
		super(new BorderLayout());
		this.parentFrame = parent;
		this.modelName = (modelName != null && !modelName.trim().isEmpty()) ? modelName.trim() : "3278-2";
		this.screenModel = new ScreenModel(this.modelName, MODELS);
		this.terminalPanel = new TerminalPanel(screenModel);
		this.dataStreamDebugger = new DataStreamDebugger();
		this.scrollBackManager = new ScrollBackManager(this, dataStreamDebugger);

		// FIX: ScrollPane is now a class field so applyColorScheme can access it
		scrollPane = new JScrollPane(terminalPanel);
		scrollPane.setBorder(null);
		scrollPane.getViewport().setBackground(Color.BLACK);
		// HIDE scrollbars by default to encourage auto-fit
		scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		add(scrollPane, BorderLayout.CENTER);

		this.statusBar = new StatusBar();
		add(statusBar, BorderLayout.SOUTH);

		// FIX: Auto-apply Amber theme for 3290 Plasma displays
		if ("3290".equals(this.modelName)) {
			applyColorScheme("Amber on Black");
		}

		// NEW: Apply user-designated default scheme (Overrides specific model defaults)
		applyDefaultScheme();

		// blinkTimer = new Timer(500, e -> terminalPanel.repaint());
		// blinkTimer.start();
		// FIX: Explicitly toggle the blink state
		blinkTimer = new Timer(500, e -> terminalPanel.toggleBlink());
		blinkTimer.start();

		setFocusable(true);

		// FIX: Disable Swing's TAB traversal
		setFocusTraversalKeysEnabled(false);

		addKeyListener(this);
		terminalPanel.addKeyListener(this);
		initializeKeyMappings();

		// --- FIX: Initialize Context Menu ---
		setupMouseShortcuts();

		// Define Listener - RESPECTS autoFitOnResize flag
		resizeListener = new ComponentAdapter() {
			@Override
			public void componentShown(ComponentEvent e) {
				terminalPanel.requestFocusInWindow();
				// On Tab Switch, if AutoFit is on (Tiles), verify fit.
				// If Manual (Tabs), we rely on snapWindow() called by the Emulator,
				// so we don't force a fit here to avoid overwriting scrollbar state.
				if (autoFitOnResize && scrollPane.getWidth() > 0 && scrollPane.getHeight() > 0) {
					terminalPanel.fitToSize(scrollPane.getWidth(), scrollPane.getHeight());
				}
			}

			@Override
			public void componentResized(ComponentEvent e) {
				// Only auto-scale the font if we are in Tile Mode
				if (autoFitOnResize && scrollPane.getWidth() > 0 && scrollPane.getHeight() > 0) {
					terminalPanel.fitToSize(scrollPane.getWidth(), scrollPane.getHeight());
				}
			}
		};

		// Add Listener
		addComponentListener(resizeListener);

		// ---------------------------------------------------------
		// FIX PART 1: Handle Tab Switching / Initial Display
		// ---------------------------------------------------------
		// --- FIX 1: Initial Layout (HierarchyListener) ---
		addHierarchyListener(e -> {
			if ((e.getChangeFlags() & HierarchyEvent.DISPLAYABILITY_CHANGED) != 0 && isDisplayable()) {
				SwingUtilities.invokeLater(() -> {
					terminalPanel.updateSize();

					// FIX: Subtract StatusBar height if scrollPane isn't laid out yet
					int w = scrollPane.getWidth();
					int h = scrollPane.getHeight();

					// Fallback if layout hasn't run yet
					if (w <= 0 || h <= 0) {
						w = getWidth();
						h = getHeight();
						if (statusBar != null && h > 0) {
							h -= statusBar.getPreferredSize().height;
						}
					}

					if (w > 0 && h > 0) {
						terminalPanel.fitToSize(w, h);
					}
				});
			}
		});
	}

	private void setupMouseShortcuts() {
		// Define our Interceptor Listener
		MouseAdapter aiShortcutListener = new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				handleMouseAction(e);
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				handleMouseAction(e);
			}

			private void handleMouseAction(MouseEvent e) {
				// Determine if this event is for a "right-click" gesture on any platform.
				// This includes physical right-clicks (SwingUtilities.isRightMouseButton)
				// and OS-emulated right-clicks (e.isPopupTrigger, which handles Mac
				// Ctrl+Click).
				boolean isRightClickGesture = SwingUtilities.isRightMouseButton(e) || e.isPopupTrigger();

				// --- CRITICAL FIX ---
				// If it's part of a right-click gesture (press or release),
				// IMMEDIATELY CONSUME the event. This prevents the TerminalPanel's
				// default MouseListeners from seeing it and collapsing the selection.
				if (isRightClickGesture) {
					e.consume(); // Mark the event as handled.
				}

				// Only perform the AI action if it's the specific "popup trigger" event
				// (usually the release on Windows, or the press/release for Mac Ctrl+Click)
				if (e.isPopupTrigger()) {
					String selectedText = terminalPanel.getSelectedText();

					// Launch AI dialog. If no text selected, it opens empty.
					showAIChatDialog(getParentFrame(), selectedText != null ? selectedText : "");
				}
			}
		};

		// --- LISTENER PRIORITY HACK (Essential for overriding default behavior) ---
		// We must ensure 'aiShortcutListener' runs BEFORE any of TerminalPanel's
		// default listeners.
		// Standard Swing adds listeners to the END of the list. We need to be at the
		// FRONT.

		// 1. Temporarily remove all existing MouseListeners from TerminalPanel
		MouseListener[] existingListeners = terminalPanel.getMouseListeners();
		for (MouseListener l : existingListeners) {
			terminalPanel.removeMouseListener(l);
		}

		// 2. Add OUR interceptor listener first
		terminalPanel.addMouseListener(aiShortcutListener);

		// 3. Add the original listeners back BEHIND ours
		for (MouseListener l : existingListeners) {
			terminalPanel.addMouseListener(l);
		}
	}

	public void setHostType(HostType t) {
		this.hostType = t;
		// Optional: Update status bar to show TSO or CMS
		if (statusBar != null)
			statusBar.setStatus("Host System set to " + t);
	}

	public HostType getHostType() {
		return this.hostType;
	}

	public String getModelName() {
		return modelName;
	}

	public Frame getParentFrame() {
		if (parentFrame != null)
			return parentFrame;
		Window w = SwingUtilities.getWindowAncestor(this);
		return (w instanceof Frame) ? (Frame) w : null;
	}

	public void setUseTLS(boolean t) {
		useTLS = t;
	}

	public void setRequestedLuName(String l) {
		requestedLuName = l;
	}

	public boolean isConnected() {
		return connected;
	}

	public Map<Integer, KeyMapping> getKeyMap() {
		return keyMap;
	}

	public Map<Character, Character> getInputCharMap() {
		return inputCharMap;
	}

	public void setDebugModeEnabled(boolean enabled) {
	    dataStreamDebugger.setDebugMode(enabled);
	    terminalPanel.setShowBorder(enabled);  // Show/hide border
	    
	    // Exit scroll mode if disabling debug
	    if (!enabled && scrollBackManager.isScrollMode()) {
	        scrollBackManager.forceExit();
	    }
	}
	
	/**
	 * Set scroll-back mode state.
	 * 
	 * @param scrollMode true to enter scroll mode, false to exit
	 */
	public void setScrollMode(boolean scrollMode) {
		this.scrollMode = scrollMode;
	}

	/**
	 * Check if currently in scroll-back mode.
	 * 
	 * @return true if in scroll mode
	 */
	public boolean isScrollMode() {
		return scrollMode;
	}

	// Getters / setters
	public int getScrollBackAid() {
		return scrollBackAid;
	}

	public void setScrollBackAid(int aid) {
		this.scrollBackAid = aid;
		saveKeyMappings();
	}

	public int getScrollForwardAid() {
		return scrollForwardAid;
	}

	public void setScrollForwardAid(int aid) {
		this.scrollForwardAid = aid;
		saveKeyMappings();
	}

	/**
	 * Get the data stream debugger instance.
	 * 
	 * @return DataStreamDebugger instance
	 */
	public DataStreamDebugger getDataStreamDebugger() {
		return dataStreamDebugger;
	}
	
	/** Always-on stream recorder (see StreamRecorder). */
	public StreamRecorder getStreamRecorder() {
		return streamRecorder;
	}
 
	/** Full text report of the recorded streams (for a toolbar/menu action). */
	public String getStreamReport() {
		return streamRecorder.formatReport(screenModel);
	}
 
	/** Write the recorded streams to ~/tn3270-dumps/tn3270-streams-<timestamp>.txt. */
	public File dumpStreams() {
		try {
			File dir = new File(System.getProperty("user.home"), "tn3270-dumps");
			File f = streamRecorder.writeReport(dir, screenModel);
			logger.info("Stream recorder dump written: " + f.getAbsolutePath());
			if (statusBar != null)
				statusBar.setStatus("Stream dump: " + f.getAbsolutePath());
			return f;
		} catch (IOException ex) {
			logger.warning("Stream dump failed: " + ex.getMessage());
			return null;
		}
	}

	/**
	 * Get the scroll-back manager instance.
	 * 
	 * @return ScrollBackManager instance
	 */
	public ScrollBackManager getScrollBackManager() {
		return scrollBackManager;
	}

	/**
	 * Get the status bar instance.
	 * 
	 * @return StatusBar instance
	 */
	public StatusBar getStatusBar() {
		return statusBar;
	}

	/**
	 * Get the terminal panel instance.
	 * 
	 * @return TerminalPanel instance
	 */
	public TerminalPanel getTerminalPanel() {
		return terminalPanel;
	}

	/**
	 * Get the screen model instance.
	 * 
	 * @return ScreenModel instance
	 */
	public ScreenModel getScreenModel() {
		return screenModel;
	}

	@Override
	public boolean requestFocusInWindow() {
		if (terminalPanel != null)
			return terminalPanel.requestFocusInWindow();
		return super.requestFocusInWindow();
	}

	private void initializeKeyMappings() {
		keyMap.put(KeyEvent.VK_BACK_QUOTE, new KeyMapping('¬', "Not"));
		inputCharMap.put('¦', '|');
		loadKeyMappings();
	}

	@SuppressWarnings("unchecked")
	public void loadKeyMappings() {
		if (!new File(KEYMAP_FILE).exists())
			return;
		try (ObjectInputStream i = new ObjectInputStream(new FileInputStream(KEYMAP_FILE))) {
			Map<Integer, KeyMapping> m = (Map<Integer, KeyMapping>) i.readObject();
			keyMap.clear();
			keyMap.putAll(m);

			Map<Character, Character> cm = (Map<Character, Character>) i.readObject();
			inputCharMap.putAll(cm);
			// NEW: Load scroll-back keys (with defaults if not present)
			try {
				scrollBackAid = i.readInt();
				scrollForwardAid = i.readInt();
			} catch (Exception e) {
				// Old file format - use defaults
				scrollBackAid = AID_PF19;
				scrollForwardAid = AID_PF20;
			}
		} catch (Exception e) {
		}
	}

	public void saveKeyMappings() {
		try (ObjectOutputStream o = new ObjectOutputStream(new FileOutputStream(KEYMAP_FILE))) {
			o.writeObject(new HashMap<>(keyMap));
			o.writeObject(inputCharMap);
			// NEW: Save scroll-back keys
			o.writeInt(scrollBackAid);
			o.writeInt(scrollForwardAid);
		} catch (Exception e) {
		}
	}

	// =======================================================================
	// 9. DELEGATES & DIALOGS
	// =======================================================================
	private void applyDefaultScheme() {
		File f = new File(DEFAULT_SCHEME_FILE);
		if (f.exists()) {
			try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(f))) {
				String name = br.readLine();
				if (name != null && !name.trim().isEmpty()) {
					name = name.trim();
					if (COLOR_SCHEMES.containsKey(name)) {
						applyColorScheme(name);
					}
				}
			} catch (Exception e) {
				// Ignore errors, fall back to default
			}
		}
	}

	public void applyColorScheme(String schemeName) {
		ColorScheme scheme = COLOR_SCHEMES.get(schemeName);
		if (scheme == null)
			return;

		screenModel.setScreenBackground(scheme.background);
		screenModel.setDefaultForeground(scheme.defaultFg);
		screenModel.setCursorColor(scheme.cursor);
		screenModel.setPalette(scheme.colors);

		terminalPanel.setBackground(scheme.background);
		terminalPanel.setForeground(scheme.defaultFg);

		// FIX: Ensure the ScrollPane viewport matches the background
		if (scrollPane != null && scrollPane.getViewport() != null) {
			scrollPane.getViewport().setBackground(scheme.background);
		}

		terminalPanel.repaint();
		if (statusBar != null)
			statusBar.setStatus("Color scheme: " + schemeName);
	}

	public void setShowCrosshair(boolean b) {
		if (terminalPanel != null)
			terminalPanel.setShowCrosshair(b);
	}

	private SSLSocketFactory createTrustAllSSLSocketFactory() {
		try {
			TrustManager[] t = new TrustManager[] { new X509TrustManager() {
				public void checkClientTrusted(java.security.cert.X509Certificate[] c, String s) {
				}

				public void checkServerTrusted(java.security.cert.X509Certificate[] c, String s) {
				}

				public java.security.cert.X509Certificate[] getAcceptedIssuers() {
					return null;
				}
			} };
			SSLContext sc = SSLContext.getInstance("TLS");
			sc.init(null, t, new java.security.SecureRandom());
			return sc.getSocketFactory();
		} catch (Exception e) {
			return (SSLSocketFactory) SSLSocketFactory.getDefault();
		}
	}

	public void connect(String h, int p) {
		this.currentHost = h;
		this.currentPort = p;
		new Thread(() -> {
			try {
				if (useTLS) {
					SocketFactory f = createTrustAllSSLSocketFactory();
					socket = f.createSocket(h, p);
					((SSLSocket) socket).setEnabledProtocols(new String[] { "TLSv1.2", "TLSv1.3" });
					socket.setSoTimeout(0);
					socket.setTcpNoDelay(true);
					((SSLSocket) socket).startHandshake();
					SwingUtilities.invokeLater(() -> {
						statusBar.setStatus("TLS: " + h);
						SwingUtilities.invokeLater(() -> terminalPanel.requestFocusInWindow());
					});
				} else {
					socket = new Socket();
					socket.connect(new InetSocketAddress(h, p), 5000);
					socket.setSoTimeout(0);
					socket.setTcpNoDelay(true);
					SwingUtilities.invokeLater(() -> {
						statusBar.setStatus("Conn: " + h);
						SwingUtilities.invokeLater(() -> terminalPanel.requestFocusInWindow());
					});
				}
				if (socket.isConnected()) {
					String ip = socket.getInetAddress().getHostAddress();
					SwingUtilities.invokeLater(() -> statusBar.setIP(ip));
				}
				input = socket.getInputStream();
				output = socket.getOutputStream();
				connected = true;
				streamRecorder.note("CONNECT " + h + ":" + p);
				tn3270eAttempted = false;
				tn3270eMode = false;
				screenModel.clearScreen();
				readerThread = new Thread(this::readLoop);
				readerThread.start();
			} catch (Exception e) {
				try {
					if (socket != null)
						socket.close();
				} catch (IOException x) {
				}
				connected = false;
				SwingUtilities.invokeLater(() -> {
					statusBar.setStatus("Failed");
					showMessageDialog("Connect Error: " + e.getMessage(), "Error", true);
				});
			}
		}).start();
	}

	public void disconnect() {
		if (connected)
			streamRecorder.note("DISCONNECT");
		connected = false;
		try {
			if (socket != null)
				socket.close();
		} catch (Exception e) {
		}
		statusBar.setStatus("Disconnected");
		statusBar.setIP("");
		terminalPanel.repaint();
	}

	public void reconnect() {
		if (currentHost != null && !currentHost.isEmpty()) {
			disconnect();
			try {
				Thread.sleep(500);
			} catch (Exception e) {
			}
			connect(currentHost, currentPort);
		}
	}

	private void readLoop() {
		byte[] buf = new byte[8192];
		ByteArrayOutputStream dataStream = new ByteArrayOutputStream();
		ByteArrayOutputStream subnegBuffer = new ByteArrayOutputStream();
		int ts = STATE_DATA;
		try {
			while (connected) {
				int n = input.read(buf);
				if (n <= 0)
					break;
				for (int i = 0; i < n; i++) {
					// byte b = buf[i];
					int b = buf[i] & 0xFF; // Convert signed byte to unsigned int (0-255)
					switch (ts) {
					case STATE_DATA:
						if (b == IAC)
							ts = STATE_IAC;
						else
							dataStream.write(b);
						break;
					case STATE_IAC:
						if (b == IAC) {
							dataStream.write(0xFF);
							ts = STATE_DATA;
						} else if (b == SB) {
							ts = STATE_SB;
							subnegBuffer.reset();
						} else if (b == WILL)
							ts = STATE_WILL;
						else if (b == WONT)
							ts = STATE_WONT;
						else if (b == DO)
							ts = STATE_DO;
						else if (b == DONT)
							ts = STATE_DONT;
						else if (b == EOR) {
							if (dataStream.size() > 0) {
								byte[] inboundRecord = dataStream.toByteArray();
								streamRecorder.recordInbound(inboundRecord, tn3270eMode, screenModel.getRows(),
										screenModel.getCols());
								process3270Data(dataStream.toByteArray());
								streamRecorder.attachPostState(screenModel);
								dataStream.reset();
							}
							ts = STATE_DATA;
						} else
							ts = STATE_DATA;
						break;
					case STATE_WILL:
						handleTelnet(WILL, b);
						ts = STATE_DATA;
						break;
					case STATE_WONT:
						handleTelnet(WONT, b);
						ts = STATE_DATA;
						break;
					case STATE_DO:
						handleTelnet(DO, b);
						ts = STATE_DATA;
						break;
					case STATE_DONT:
						handleTelnet(DONT, b);
						ts = STATE_DATA;
						break;
					case STATE_SB:
						if (b == SE) {
							byte[] sn = subnegBuffer.toByteArray();
							// if (sn.length > 0 && sn[sn.length - 1] == IAC) {
							if (sn.length > 0 && (sn[sn.length - 1] & 0xFF) == IAC) {
								handleSubneg(Arrays.copyOf(sn, sn.length - 1));
								ts = STATE_DATA;
							} else
								subnegBuffer.write(b);
						} else if (b == IAC)
							subnegBuffer.write(b);
						else
							subnegBuffer.write(b);
						break;
					}
				}
			}
		} catch (Exception e) {
			if (connected)
				statusBar.setStatus("Connection lost.");
		}
		disconnect();
	}

	private void handleTelnet(int cmd, int opt) throws IOException {
		if (cmd == DO && (opt == OPT_BINARY || opt == OPT_EOR))
			sendTelnet(WILL, opt);
		else if (cmd == WILL && (opt == OPT_BINARY || opt == OPT_EOR))
			sendTelnet(DO, opt);
		else if (cmd == DO && opt == OPT_TERMINAL_TYPE)
			sendTelnet(WILL, opt);
		else if (cmd == DO && opt == OPT_TN3270E) {
			if (!tn3270eAttempted) {
				tn3270eAttempted = true;
				sendTelnet(WILL, opt);
			} else
				sendTelnet(WONT, opt);
		} else if (cmd == WILL && opt == OPT_TN3270E) {
			if (!tn3270eAttempted) {
				tn3270eAttempted = true;
				sendTelnet(DO, opt);
			} else
				sendTelnet(DONT, opt);
		} else if (cmd == WONT && opt == OPT_TN3270E) {
			sendTelnet(DONT, opt);
			tn3270eMode = false;
		} else if (cmd == DONT && opt == OPT_TN3270E) {
			sendTelnet(WONT, opt);
			tn3270eMode = false;
		} else if (cmd == WILL)
			sendTelnet(DONT, opt);
		else if (cmd == DO)
			sendTelnet(WONT, opt);
		else if (cmd == WONT)
			sendTelnet(DONT, opt);
		else if (cmd == DONT)
			sendTelnet(WONT, opt);
	}

	private void handleSubneg(byte[] d) throws IOException {
		if (d.length < 2)
			return;
		if (d[0] == OPT_TERMINAL_TYPE && d[1] == 1) {
			ByteArrayOutputStream b = new ByteArrayOutputStream();
			b.write(IAC);
			b.write(SB);
			b.write(OPT_TERMINAL_TYPE);
			b.write(0);
			String negModel = modelName;
			if ("3290".equals(modelName)) {
				negModel = "DYNAMIC";
			} else {
				negModel = modelName + "-E";
			}
			b.write(("IBM-" + negModel).getBytes());
			b.write(IAC);
			b.write(SE);
			output.write(b.toByteArray());
			output.flush();
		} else if (d[0] == OPT_TN3270E) {
			int op = d[1] & 0xFF;
			if (op == TN3270E_OP_SEND && d[2] == TN3270E_OP_DEVICE_TYPE) {
				ByteArrayOutputStream b = new ByteArrayOutputStream();
				b.write(IAC);
				b.write(SB);
				b.write(OPT_TN3270E);
				b.write(TN3270E_OP_DEVICE_TYPE);
				b.write(TN3270E_OP_REQUEST);
				String negModel = modelName;
				if ("3290".equals(modelName)) {
					negModel = "DYNAMIC";
				} else {
					negModel = modelName + "-E";
				}
				b.write(("IBM-" + negModel).getBytes());
				if (!requestedLuName.isEmpty()) {
					b.write(TN3270E_OP_CONNECT);
					b.write(requestedLuName.getBytes());
				}
				b.write(IAC);
				b.write(SE);
				output.write(b.toByteArray());
				output.flush();
			} else if (op == TN3270E_OP_DEVICE_TYPE && d[2] == TN3270E_OP_IS) {
				tn3270eMode = true;
				ByteArrayOutputStream b = new ByteArrayOutputStream();
				b.write(IAC);
				b.write(SB);
				b.write(OPT_TN3270E);
				b.write(TN3270E_OP_FUNCTIONS);
				b.write(TN3270E_OP_REQUEST);
				b.write(0x00);       // BIND-IMAGE
				b.write(0x01);       // SCS-CTL-CODES
				b.write(0x02);       // RESPONSES
				//b.write(0x03);       // SYSREQ - REMOVED: 0x03 (Invalid per RFC 2355)
				b.write(IAC);
				b.write(SE);
				output.write(b.toByteArray());
				output.flush();
			} else if (op == TN3270E_OP_FUNCTIONS) {
				if (d[2] == TN3270E_OP_IS) {
					// Parse the functions confirmed by the host
					
	                supportsBindImage = false;
	                supportsResponses = false;
	                for (int idx = 3; idx < d.length; idx++) {
	                    int func = d[idx] & 0xFF;
	                    if (func == 0x00) supportsBindImage = true;
	                    if (func == 0x02) supportsResponses = true;
	                }
	                
	                tn3270eMode = true;
	                
					sendQueryResponse();
				} else if (d[2] == TN3270E_OP_REQUEST) {
					ByteArrayOutputStream b = new ByteArrayOutputStream();
					b.write(IAC);
					b.write(SB);
					b.write(OPT_TN3270E);
					b.write(TN3270E_OP_FUNCTIONS);
					b.write(TN3270E_OP_IS);
					
					// NOT sending 00, 01, 02, and 03 in sequence below, breaks OSA ICC!!!!
					// (I think the code below is wrong anyway, as it assumes there were 3 function
					// bytes requested by the host, so we may be sending garbage).
					// Copy all function bytes requested by the server (starting at index 3 in d)
	                //for (int i = 3; i < d.length; i++) {
	                //    b.write(d[i]);
	                //}
	                
					b.write(0x00);
					b.write(0x01);
					b.write(0x02);
					b.write(0x03);
					b.write(IAC);
					b.write(SE);
					output.write(b.toByteArray());
					output.flush();
				}
			}
		}
	}

	private void sendTelnet(int c, int o) throws IOException {
		output.write(new byte[] { (byte) IAC, (byte) c, (byte) o });
		output.flush();
	}

	/**
	 * Processes incoming 3270 data.
	 * 
	 * REGRESSION NOTE: TN3270E OPTIMISTIC NEGOTIATION We check 'data[0] ==
	 * TN3270E_DT_3270_DATA' before stripping the 5-byte header.
	 * 
	 * The Problem: Hosts often send the first screen of data (Standard 3270)
	 * immediately after sending the "DO TN3270E" negotiation request, without
	 * waiting for our "WILL TN3270E".
	 * 
	 * The Fix: Even if 'tn3270eMode' is true in our state machine, we must validate
	 * the header byte. If data[0] is NOT 0x00, it is likely an optimistic Standard
	 * 3270 packet slipping in during the transition. In that case, we treat offset
	 * as 0 (Standard) instead of 5 (Extended), preventing data corruption.
	 */
	private void process3270Data(byte[] data) {
		if (data.length < 1)
			return;

		if (dataStreamDebugger != null && dataStreamDebugger.isDebugMode()) {
			// Determine the offset where the actual command starts
			int captureOffset = 0;

			// Check if TN3270E mode with valid header
			if (tn3270eMode && data.length >= 5 && (data[0] & 0xFF) == TN3270E_DT_3270_DATA) {
				captureOffset = 5; // Skip TN3270E header
			}

			// Capture the data stream with the command offset
			if (captureOffset < data.length) {
				dataStreamDebugger.captureDataStream(data, captureOffset);
			}
		}

		int off = 0;
		// if (tn3270eMode && data.length >= 5 && data[0] == TN3270E_DT_3270_DATA)
		// off = 5;

		// FIX: Only strip TN3270E header if mode is active AND the header looks valid.
		// TN3270E Data Header always starts with DataType 0x00 (3270-DATA).
		// Standard 3270 Commands (Write, Erase/Write) start with 0xFx or 0x6F.
		if (tn3270eMode && data.length >= 5 && (data[0] & 0xFF) == TN3270E_DT_3270_DATA) {
			off = 5;
		} else if (tn3270eMode && data.length > 0 && data[0] != TN3270E_DT_3270_DATA) {
			// We negotiated TN3270E, but received a packet without the 0x00 header.
			// This is likely an optimistic packet sent by the host during negotiation
			// switch-over.
			// Treat it as standard 3270 data (offset 0).
			off = 0;
		} // Else print a datastream error message

		if (off >= data.length)
			return;

		// byte cmd = data[off++];
		int cmd = data[off++] & 0xFF;
		if (cmd == CMD_ERASE_WRITE_05 || cmd == CMD_ERASE_WRITE_F5 || cmd == CMD_ERASE_WRITE_ALTERNATE_7E
				|| cmd == CMD_ERASE_WRITE_ALTERNATE_0D)
			screenModel.clearScreen();
		if (cmd == CMD_WRITE_01 || cmd == CMD_WRITE_F1 || cmd == CMD_ERASE_WRITE_05 || cmd == CMD_ERASE_WRITE_F5
				|| cmd == CMD_ERASE_WRITE_ALTERNATE_0D || cmd == CMD_ERASE_WRITE_ALTERNATE_7E) {
			if (cmd == CMD_ERASE_WRITE_ALTERNATE_0D || cmd == CMD_ERASE_WRITE_ALTERNATE_7E) {
				if (!screenModel.isAlternateSize()) {
					screenModel.setUseAlternateSize(true);
					terminalPanel.updateSize();

					// FIX: Snap window on model change
					SwingUtilities.invokeLater(this::snapWindow);
				}
			} else if (cmd == CMD_ERASE_WRITE_05 || cmd == CMD_ERASE_WRITE_F5) {
				if (screenModel.isAlternateSize()) {
					screenModel.setUseAlternateSize(false);
					terminalPanel.updateSize();

					// FIX: Snap window on model change
					SwingUtilities.invokeLater(this::snapWindow);
				}
			}
			if (off < data.length) {
				byte wcc = data[off++];
				if ((wcc & WCC_RESET) != 0) {
					if (!programCheckLatched)
						keyboardLocked = false;
					replyModeFlags = 0;

					// FIX: Reset Insert Mode on Keyboard Unlock
					if (insertMode) {
						insertMode = false;
						// Visually reset cursor to Block (or user preference if we tracked it)
						terminalPanel.setCursorStyle(TerminalPanel.CursorStyle.BLOCK);
						if (statusBar != null)
							statusBar.setStatus("Overwrite Mode");
					}
				}
				if ((wcc & WCC_RESET_MDT) != 0)
					screenModel.resetMDT();
				if ((wcc & WCC_ALARM) != 0 && enableSound)
					Toolkit.getDefaultToolkit().beep();

				// processOrders(data, off);
				// FIX: Determine correct starting buffer address
				// CMD_WRITE (0x01/0xF1) starts at CURRENT cursor position.
				// CMD_ERASE_WRITE (0x05/etc) starts at 0 (screen was cleared).
				int initialPos = 0;
				if (cmd == CMD_WRITE_01 || cmd == CMD_WRITE_F1) {
					initialPos = screenModel.getCursorPos();
				}

				try {
					processOrders(data, off, initialPos);
				} catch (DataStreamException error) {
					latchProgramCheck(error);
				}

				// --- FIX: Notify the uploader thread that screen state changed ---
				// We do this AFTER processing orders so isStatusNotAccepted() sees new text.
				synchronized (keyboardLockMonitor) {
					keyboardLockMonitor.notifyAll();
				}
			}
			if (!programCheckLatched)
				keyboardLocked = false;
		} else if (cmd == CMD_READ_MODIFIED_F6 || cmd == CMD_READ_MODIFIED_06)
		    sendAID(lastAID, false);
		else if (cmd == CMD_READ_MODIFIED_ALL_6E)
			sendAID(lastAID, true);
		else if (cmd == CMD_READ_BUFFER_02 || cmd == CMD_READ_BUFFER_F2)
			sendReadBuffer();
		else if (cmd == CMD_WSF_11 || cmd == CMD_WSF_F3)
			processWSF(data, off);
		else if (cmd == CMD_ERASE_ALL_UNPROTECTED_0F || cmd == CMD_ERASE_ALL_UNPROTECTED_6F)
			eraseAllUnprotected();
		else
			latchProgramCheck(new DataStreamException(750, "Invalid command", cmd, off - 1, cmd));

		// OPTIMIZATION: Check if screen has blinking attributes
		boolean hasBlink = false;
		byte[] highlights = screenModel.getHighlight();
		int size = screenModel.getSize();

		// Fast scan of the highlight array
		for (int i = 0; i < size; i++) {
			// 0xF1 is the code for Blink
			if ((highlights[i] & 0xFF) == 0xF1) {
				hasBlink = true;
				break;
			}
		}
		terminalPanel.setHasBlinkingText(hasBlink);

		terminalPanel.repaint();

		// Force layout re-check
		this.revalidate();

		updateStatusBar();
	}

	/**
	 * Replay a data stream for scroll-back functionality. This processes the data
	 * stream without capturing it again.
	 * 
	 * @param data The complete data stream to replay
	 */
	public void replayDataStream(byte[] data) {
		// Temporarily disable debug mode to avoid re-capturing during replay
		boolean wasDebugMode = false;
		if (dataStreamDebugger != null) {
			wasDebugMode = dataStreamDebugger.isDebugMode();
			dataStreamDebugger.setDebugMode(false);
		}

		try {
			// Call the existing processing method
			process3270Data(data);
		} finally {
			// Restore debug mode state
			if (dataStreamDebugger != null) {
				dataStreamDebugger.setDebugMode(wasDebugMode);
			}
		}
	}
	
	private void latchProgramCheck(DataStreamException error) {
		lastDataStreamError = error;
		programCheckLatched = true;
		keyboardLocked = true;
		screenModel.setKeyboardLocked(true);
		String detail = error.reason;
		String diagnostic = getLastDataStreamErrorDetails();
		SwingUtilities.invokeLater(() -> {
			if (programCheckLatched && statusBar != null) {
				statusBar.setProgramCheck(error.progCode, detail, diagnostic);
			}
		});
		logger.warning(String.format(
				"3270 data-stream error: %s; PROG=%s; order=X'%02X'; stream offset=%d; value=%s",
				detail, error.progCode > 0 ? Integer.toString(error.progCode) : "unassigned",
				error.order & 0xFF, error.streamOffset,
				error.offendingValue >= 0 ? String.format("X'%X'", error.offendingValue) : "n/a"));
	}

	/** Return the detailed diagnostic for the last parser error, if any. */
	public String getLastDataStreamErrorDetails() {
		DataStreamException error = lastDataStreamError;
		if (error == null)
			return null;
		return String.format("%s; PROG=%s; order=X'%02X'; stream offset=%d; value=%s",
				error.reason, error.progCode > 0 ? Integer.toString(error.progCode) : "unassigned",
				error.order & 0xFF, error.streamOffset,
				error.offendingValue >= 0 ? String.format("X'%02X'", error.offendingValue & 0xFF) : "n/a");
	}

	/** Clear the local program-check indication, equivalent to pressing RESET. */
	public void resetProgramCheck() {
		if (!programCheckLatched)
			return;
		programCheckLatched = false;
		lastDataStreamError = null;
		keyboardLocked = false;
		screenModel.setKeyboardLocked(false);
		if (statusBar != null)
			statusBar.clearProgramCheck();
		terminalPanel.repaint();
	}

	private void processOrders(byte[] data, int offset, int initialPos) {
	    int p = initialPos;
	    int i = offset;
	    int bufLen = screenModel.getSize();
	    char c;

	    if (bufLen <= 0) {
	        return;
	    }

	    // Current character-level attributes established by SA.
	    // A new Write-type command starts with default attributes.
	    byte activeColor = 0;
	    byte activeHighlight = 0;
	    byte activeCharset = 0;

	    screenModel.setCurrentColor((byte) 0);
	    screenModel.setCurrentHighlight((byte) 0);
	    screenModel.setCurrentCharset((byte) 0);

	    /*
	     * Used by PT.
	     *
	     * IBM PT behavior depends on whether PT immediately follows
	     * a data character or an order/control sequence.
	     *
	     * Data character -> null the remainder of the current field.
	     * Order sequence -> do not perform that null fill.
	     */
	    boolean previousWasData = false;
	    boolean ptNullFillPendingAtZero = false;

	    while (i < data.length) {

	        int orderOffset = i;
	        int b = data[i++] & 0xFF;

	        boolean ptFollowsData = previousWasData;
	        boolean ptContinuesNullFill = ptNullFillPendingAtZero;
	        previousWasData = false;
	        ptNullFillPendingAtZero = false;

	        /*
	         * SF - Start Field
	         *
	         * The following byte is the field attribute.
	         * SF resets extended field attributes at this position.
	         * It does not reset the active SA character attributes.
	         */
	        if (b == ORDER_SF) {

	            if (i >= data.length) {
	                throw new DataStreamException(754, "Short SF order", b, orderOffset, -1);
	            }

	            screenModel.setAttr(p, data[i++]);
	            screenModel.setFieldStart(p, true);
	            screenModel.setChar(p, ' ');

	            screenModel.setExtendedColor(p, (byte) 0);
	            screenModel.setHighlight(p, (byte) 0);
	            screenModel.setCharset(p, (byte) 0);

	            screenModel.setCurrentColor(activeColor);
	            screenModel.setCurrentHighlight(activeHighlight);
	            screenModel.setCurrentCharset(activeCharset);

	            p = (p + 1) % bufLen;
	        }

	        /*
	         * SFE - Start Field Extended
	         *
	         * Unspecified field attributes receive their defaults.
	         * The last occurrence of a repeated attribute type wins.
	         */
	        else if (b == ORDER_SFE) {

	            if (i >= data.length) {
	                throw new DataStreamException(754, "Short SFE order", b, orderOffset, -1);
	            }

	            int count = data[i++] & 0xFF;

	            // Validate the complete attribute-pair sequence
	            // before changing the screen.
	            if (i + (count * 2) > data.length) {
	                throw new DataStreamException(754, "Short SFE attrs", b, orderOffset, count);
	            }

	            byte fieldAttr = 0;
	            byte fieldColor = 0;
	            byte fieldHighlight = 0;
	            byte fieldCharset = 0;

	            for (int k = 0; k < count; k++) {
	                int pairOffset = i + (k * 2);
	                int type = data[pairOffset] & 0xFF;
	                int value = data[pairOffset + 1] & 0xFF;
	                validateExtendedAttribute(type, value, b, pairOffset);
	            }

	            for (int k = 0; k < count; k++) {
	                int type = data[i++] & 0xFF;
	                byte value = data[i++];

	                if (type == ATTR_FIELD) {
	                    fieldAttr = value;

	                } else if (type == ATTR_FOREGROUND) {
	                    fieldColor = normalizeColor(value);

	                } else if (type == ATTR_HIGHLIGHTING) {
	                    fieldHighlight = value;

	                } else if (type == ATTR_CHAR_SET) {
	                    fieldCharset = value;
	                }

	                /*
	                 * Other extended field attribute types are not
	                 * represented by the current ScreenModel.
	                 * They are therefore not stored here.
	                 */
	            }

	            screenModel.setChar(p, ' ');
	            screenModel.setAttr(p, fieldAttr);
	            screenModel.setFieldStart(p, true);
	            screenModel.setExtendedColor(p, fieldColor);
	            screenModel.setHighlight(p, fieldHighlight);
	            screenModel.setCharset(p, fieldCharset);

	            /*
	             * SFE establishes field attributes at this field
	             * attribute position. It does not change the active
	             * character-level SA state.
	             */
	            p = (p + 1) % bufLen;
	        }

	        /*
	         * SBA - Set Buffer Address
	         */
	        else if (b == ORDER_SBA) {

	            if (i + 1 >= data.length) {
	                throw new DataStreamException(754, "Short SBA addr", b, orderOffset, -1);
	            }

	            int address = decode3270Address(data[i], data[i + 1]);
	            if (address < 0) {
	                throw new DataStreamException(752, "Bad SBA addr", b, orderOffset,
	                        ((data[i] & 0xFF) << 8) | (data[i + 1] & 0xFF));
	            }
	            p = address;
	            i += 2;
	        }

	        /*
	         * IC - Insert Cursor
	         *
	         * Set the cursor at the current buffer address.
	         * Do not advance the buffer address.
	         */
	        else if (b == ORDER_IC) {

	            screenModel.setCursorPos(p);
	        }

	        /*
	         * PT - Program Tab
	         *
	         * If PT immediately follows data, null the remainder
	         * of the current field, including protected fields.
	         *
	         * Character attributes of nulled positions are reset.
	         */
	        else if (b == ORDER_PT) {

            if (screenModel.isFieldStart(p) && !screenModel.isProtected(p)) {
                p = (p + 1) % bufLen;

            } else {
                boolean didNullFill = false;
                if (ptFollowsData || ptContinuesNullFill) {
                    int q = ptContinuesNullFill ? 0 : p;

                    // PT null-fill stops at the final buffer location.
                    // A consecutive PT resumes at address zero.
                    while (q < bufLen && !screenModel.isFieldStart(q)) {
                        screenModel.setChar(q, '\0');
                        screenModel.setExtendedColor(q, (byte) 0);
                        screenModel.setHighlight(q, (byte) 0);
                        screenModel.setCharset(q, (byte) 0);
                        q++;
                    }

                    didNullFill = true;
                    ptNullFillPendingAtZero = (q == bufLen);
                    p = (q == bufLen) ? 0 : q;
                }

                boolean found = false;
                for (int q = p; q < bufLen; q++) {
                    // If PT starts on a field attribute, skip that field.
                    if (!didNullFill && q == p && screenModel.isFieldStart(q)) {
                        continue;
                    }
                    if (screenModel.isFieldStart(q)
                            && !screenModel.isProtected(q)) {
                        p = (q + 1) % bufLen;
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    p = 0;
                }
            }
        }

        /*
	         * RA - Repeat to Address
	         *
	         * Format:
	         *   RA
	         *   stop address (2 bytes)
	         *   repeat character (one byte, optionally GE + byte)
	         *
	         * The stop address is exclusive.
	         * If stop address equals the current address, the
	         * entire presentation space is filled.
	         */
	        else if (b == ORDER_RA) {

	            if (i + 2 >= data.length) {
	                throw new DataStreamException(754, "Short RA order", b, orderOffset, -1);
	            }

	            int end = decode3270Address(data[i], data[i + 1]);
	            if (end < 0) {
	                throw new DataStreamException(752, "Bad RA addr", b, orderOffset,
	                        ((data[i] & 0xFF) << 8) | (data[i + 1] & 0xFF));
	            }
	            i += 2;

	            char repeatChar;
	            byte repeatCharset = activeCharset;

	            // A GE sequence specifies a graphic character.
	            if ((data[i] & 0xFF) == ORDER_GE) {

	                if (i + 1 >= data.length) {
	                    throw new DataStreamException(754, "Short RA GE", b, orderOffset, -1);
	                }

	                int value = data[i + 1] & 0xFF;

	                if (!isValidGECode(value)) {
					throw new DataStreamException(755, "Bad RA GE char", ORDER_GE, i, value);
				}

				if (value == 0x4F) {
	                    repeatChar = '|';
	                } else {
	                    repeatChar = EBCDIC_TO_APL[value];
	                }

	                repeatCharset = CHARSET_APL;
	                i += 2;
	            }

	            // Ordinary repeated character.
	            else {

	                int value = data[i++] & 0xFF;

	                if (isFormatControlCode(value)) {
					repeatChar = decodeBufferCharacter(value, false);
					repeatCharset = 0;

				} else if (value == 0x4F) {
					repeatChar = '|';

	                } else if ((activeCharset & 0xFF)
	                        == (CHARSET_APL & 0xFF)) {

	                    repeatChar = EBCDIC_TO_APL[value];

	                } else {
	                    repeatChar = EBCDIC_TO_ASCII[value];
	                }
	            }

	            int repeatCount;

	            if (end == p) {
	                repeatCount = bufLen;
	            } else {
	                repeatCount = (end - p + bufLen) % bufLen;
	            }

	            for (int n = 0; n < repeatCount; n++) {

	                screenModel.setChar(p, repeatChar);
	                screenModel.setAttr(p, (byte) 0);
	                screenModel.setFieldStart(p, false);
	                screenModel.setExtendedColor(p, activeColor);
	                screenModel.setHighlight(p, activeHighlight);
	                screenModel.setCharset(p, repeatCharset);

	                p = (p + 1) % bufLen;
	            }
	        }

	        /*
	         * EUA - Erase Unprotected to Address
	         *
	         * Erase unprotected character positions from the
	         * current address up to, but not including, the
	         * specified stop address.
	         *
	         * If start and stop addresses are equal, erase all
	         * unprotected character positions in the buffer.
	         */
	        else if (b == ORDER_EUA) {

	            if (i + 1 >= data.length) {
	                throw new DataStreamException(754, "Short EUA addr", b, orderOffset, -1);
	            }

	            int end = decode3270Address(data[i], data[i + 1]);
	            if (end < 0) {
	                throw new DataStreamException(752, "Bad EUA addr", b, orderOffset,
	                        ((data[i] & 0xFF) << 8) | (data[i + 1] & 0xFF));
	            }
	            i += 2;

	            if (p == end) {

	                for (int q = 0; q < bufLen; q++) {

	                    if (!screenModel.isFieldStart(q)
	                            && !screenModel.isProtected(q)) {

	                        screenModel.setChar(q, '\0');
	                        screenModel.setExtendedColor(q, (byte) 0);
	                        screenModel.setHighlight(q, (byte) 0);
	                        screenModel.setCharset(q, (byte) 0);
	                    }
	                }

	            } else {

	                while (p != end) {

	                    if (!screenModel.isFieldStart(p)
	                            && !screenModel.isProtected(p)) {

	                        screenModel.setChar(p, '\0');
	                        screenModel.setExtendedColor(p, (byte) 0);
	                        screenModel.setHighlight(p, (byte) 0);
	                        screenModel.setCharset(p, (byte) 0);
	                    }

	                    p = (p + 1) % bufLen;
	                }
	            }
	        }

	        /*
	         * MF - Modify Field (X'2C')
	         *
	         * Modify only the specified attributes of the field
	         * at the current buffer address.
	         *
	         * Unspecified attributes remain unchanged.
	         * The current buffer address must contain a field
	         * attribute.
	         */
	        else if (b == ORDER_MF) {

	            if (i >= data.length) {
	                throw new DataStreamException(754, "Short MF order", b, orderOffset, -1);
	            }

	            int count = data[i++] & 0xFF;

	            // Validate the complete attribute-pair sequence
	            // before changing the existing field.
	            if (i + (count * 2) > data.length) {
	                throw new DataStreamException(754, "Short MF attrs", b, orderOffset, count);
	            }

	            if (!screenModel.isFieldStart(p)) {
	                // MF requires the current address to contain
	                // a field attribute. The current parser does
	                // not have a dedicated negative-response path
	                // for this condition.
	                throw new DataStreamException(0, "MF not field", b, orderOffset, p);
	            }

	            for (int k = 0; k < count; k++) {
	                int pairOffset = i + (k * 2);
	                int type = data[pairOffset] & 0xFF;
	                int value = data[pairOffset + 1] & 0xFF;
	                validateExtendedAttribute(type, value, b, pairOffset);
	            }

	            for (int k = 0; k < count; k++) {
	                int type = data[i++] & 0xFF;
	                byte value = data[i++];

	                if (type == ATTR_FIELD) {
	                    screenModel.setAttr(p, value);

	                } else if (type == ATTR_FOREGROUND) {
	                    screenModel.setExtendedColor(
	                            p, normalizeColor(value));

	                } else if (type == ATTR_HIGHLIGHTING) {
	                    screenModel.setHighlight(p, value);

	                } else if (type == ATTR_CHAR_SET) {
	                    screenModel.setCharset(p, value);
	                }

	                /*
	                 * Other extended field attribute types are
	                 * not represented by the current ScreenModel.
	                 */
	            }

	            // MF advances one position after the field attribute.
	            p = (p + 1) % bufLen;
	        }

	        /*
	         * SA - Set Attribute
	         *
	         * These attributes apply to subsequent character data.
	         */
	        else if (b == ORDER_SA) {

	            if (i + 1 >= data.length) {
	                throw new DataStreamException(754, "Short SA order", b, orderOffset, -1);
	            }

	            int pairOffset = i;
	            int type = data[i++] & 0xFF;
	            byte value = data[i++];
	            validateExtendedAttribute(type, value & 0xFF, b, pairOffset);

	            if (type == ATTR_FOREGROUND) {

	                activeColor = normalizeColor(value);
	                screenModel.setCurrentColor(activeColor);

	            } else if (type == ATTR_HIGHLIGHTING) {

	                activeHighlight = value;
	                screenModel.setCurrentHighlight(activeHighlight);

	            } else if (type == ATTR_CHAR_SET) {

	                activeCharset = value;
	                screenModel.setCurrentCharset(activeCharset);

	            } else if (type == 0x00 && (value & 0xFF) == 0x00) {

	                // SA Reset All Attributes.
	                activeColor = 0;
	                activeHighlight = 0;
	                activeCharset = 0;

	                screenModel.setCurrentColor((byte) 0);
	                screenModel.setCurrentHighlight((byte) 0);
	                screenModel.setCurrentCharset((byte) 0);
	            }
	        }

	        /*
	         * GE - Graphic Escape
	         *
	         * The following byte is interpreted using the APL
	         * graphic character table.
	         */
	        else if (b == ORDER_GE) {

	            if (i >= data.length) {
	                throw new DataStreamException(754, "Short GE order", b, orderOffset, -1);
	            }

	            int value = data[i++] & 0xFF;

	            if (!isValidGECode(value)) {
				throw new DataStreamException(755, "Bad GE char", b, orderOffset, value);
			}

			if (value == 0x4F) {
	                c = '|';
	            } else {
	                c = EBCDIC_TO_APL[value];
	            }

	            screenModel.setChar(p, c);
	            screenModel.setAttr(p, (byte) 0);
	            screenModel.setFieldStart(p, false);
	            screenModel.setExtendedColor(p, activeColor);
	            screenModel.setHighlight(p, activeHighlight);
	            screenModel.setCharset(p, CHARSET_APL);

	            p = (p + 1) % bufLen;

	            // GE plus its following byte represents one data character.
	            previousWasData = true;
	        }

	        /*
	         * Ordinary character data.
	         */
	        else {

			if (isFormatControlCode(b)) {
				c = decodeBufferCharacter(b, false);

			} else if (b == 0x4F) {
				c = '|';

	            } else if ((activeCharset & 0xFF)
	                    == (CHARSET_APL & 0xFF)) {

	                c = EBCDIC_TO_APL[b];

	            } else {
	                c = EBCDIC_TO_ASCII[b];
	            }

	            screenModel.setChar(p, c);
	            screenModel.setAttr(p, (byte) 0);
	            screenModel.setFieldStart(p, false);
	            screenModel.setExtendedColor(p, activeColor);
	            screenModel.setHighlight(p, activeHighlight);
	            screenModel.setCharset(p, activeCharset);

	            p = (p + 1) % bufLen;

	            previousWasData = true;
	        }
	    }
	}	
	
private void processOrdersLatest(byte[] data, int offset, int initialPos) {
    int p = initialPos;
    int i = offset;
    int[] idx = { 0 };
    char c;
    int bufLen = screenModel.getSize();
    
    // Running character attributes (SA state).
    // Write-type commands reset these attributes to defaults.
    byte activeColor = 0;
    byte activeHighlight = 0;
    byte activeCharset = 0;

    screenModel.setCurrentColor((byte) 0);
    screenModel.setCurrentHighlight((byte) 0);
    screenModel.setCurrentCharset((byte) 0);
 
    //True only when the immediately preceding stream item was
    //an ordinary data character (including a null character).
    //RA-generated characters do not count as ordinary data here.
    boolean previousWasData = false;

    while (i < data.length) {
        int b = data[i++] & 0xFF;

        boolean ptFollowsData = previousWasData;
        previousWasData = false;
        
        if (b == ORDER_SF) {
            if (i < data.length) {
                screenModel.setAttr(p, data[i++]);
                screenModel.setChar(p, ' ');

                // SF has no extended field attributes
                screenModel.setExtendedColor(p, (byte) 0);
                screenModel.setHighlight(p, (byte) 0);
                screenModel.setCharset(p, (byte) 0);

                // SA state is NOT reset by SF
                screenModel.setCurrentColor(activeColor);
                screenModel.setCurrentHighlight(activeHighlight);
                screenModel.setCurrentCharset(activeCharset);

                p = (p + 1) % bufLen;
            }

        } else if (b == ORDER_SFE) {
            if (i < data.length) {
                int count = data[i++] & 0xFF;

                byte a = 0;
                byte col = 0;
                byte hl = 0;
                byte cs = 0;

                //boolean hasCs = false;

                for (int k = 0; k < count; k++) {
                    if (i + 1 >= data.length)
                        break;

                    int t = data[i++] & 0xFF;
                    int v = data[i++] & 0xFF;

                    if (t == ATTR_FIELD) {
                        a = (byte) v;

                    } else if (t == ATTR_FOREGROUND) {
                        col = normalizeColor((byte) v);

                    } else if (t == ATTR_HIGHLIGHTING) {
                        hl = (byte) v;

                    } else if (t == ATTR_CHAR_SET) {
                        cs = (byte) v;
                        //hasCs = true;
                    }
                }

                // SFE attributes belong to the field attribute cell.
                // Do not inherit character-level SA state here.
                screenModel.setChar(p, ' ');
                screenModel.setAttr(p, a);
                screenModel.setExtendedColor(p, col);
                screenModel.setHighlight(p, hl);
                screenModel.setCharset(p, cs);

                // An explicitly specified SFE charset establishes
                // the charset for subsequent characters in this field.
                //if (hasCs) {
                //    activeCharset = cs;
                //    screenModel.setCurrentCharset(cs);
                //}

                p = (p + 1) % bufLen;
            }

        } else if (b == ORDER_SBA) {
            if (i + 1 < data.length) {
                p = decode3270Address(data[i], data[i + 1]);
                i += 2;
            }

        } else if (b == ORDER_IC) {
            screenModel.setCursorPos(p);

        } else if (b == ORDER_PT) {
            /*
             * IBM 3270 PT behavior:
             *
             * If PT immediately follows an ordinary data character,
             * null the remainder of the current field.
             *
             * This applies to protected AND unprotected fields.
             *
             * Do not null-fill when PT immediately follows another
             * command/order sequence (SBA, IC, RA, etc.).
             */

            if (ptFollowsData) {

                int q = p;

                // Null from the current buffer address through the
                // end of this field, stopping before the next
                // field attribute.
                //
                // The modulo handles a field that wraps around
                // the end of the presentation space.
                for (int n = 0; n < bufLen; n++) {

                    if (screenModel.isFieldStart(q))
                        break;

                    screenModel.setChar(q, '\0');

                    // PT nulls reset character-level attributes.
                    screenModel.setExtendedColor(q, (byte) 0);
                    screenModel.setHighlight(q, (byte) 0);
                    screenModel.setCharset(q, (byte) 0);

                    q = (q + 1) % bufLen;
                }
            }

            /*
             * Now advance to the first character position of
             * the next unprotected field.
             *
             * IBM specifies that the search stops at the end
             * of the buffer. If no unprotected field is found,
             * the buffer address becomes zero.
             */

            boolean found = false;

            for (int n = 0; n < bufLen; n++) {

                if (p >= bufLen)
                    break;

                if (screenModel.isFieldStart(p)
                        && !screenModel.isProtected(p)) {

                    // Skip the field attribute byte.
                    p = (p + 1) % bufLen;
                    found = true;
                    break;
                }

                p++;
            }

            if (!found)
                p = 0;

        } else if (b == ORDER_RA) {
            if (i + 1 < data.length) {
                int end = decode3270Address(data[i], data[i + 1]);

                idx[0] = i + 2;
                c = fetchDisplayChar(data, idx);
                i = idx[0];
                /*
                while (p != end) {
                    screenModel.setChar(p, c);
                    screenModel.setAttr(p, (byte) 0);
                    screenModel.setExtendedColor(p, activeColor);
                    screenModel.setHighlight(p, activeHighlight);
                    screenModel.setCharset(p, activeCharset);

                    p = (p + 1) % bufLen;
                }
                */
                int count = (end == p) ? bufLen : (end - p + bufLen) % bufLen;

                for (int n = 0; n < count; n++) {
                    screenModel.setChar(p, c);
                    screenModel.setAttr(p, (byte) 0);
                    screenModel.setExtendedColor(p, activeColor);
                    screenModel.setHighlight(p, activeHighlight);
                    screenModel.setCharset(p, activeCharset);

                    p = (p + 1) % bufLen;
                }
            }

        } else if (b == ORDER_EUA) {
            if (i + 1 < data.length) {
                int end = decode3270Address(data[i], data[i + 1]);
                i += 2;

                if (p == end) {
                    for (int k = 0; k < bufLen; k++) {
                        if (!screenModel.isProtected(k)
                                && !screenModel.isFieldStart(k)) {
                            screenModel.setChar(k, '\0');
                            screenModel.setExtendedColor(k, (byte) 0);
                            screenModel.setHighlight(k, (byte) 0);
                            screenModel.setCharset(k, (byte) 0);
                        }
                    }
                } else {
                    while (p != end) {
                        if (!screenModel.isProtected(p)
                                && !screenModel.isFieldStart(p)) {
                            screenModel.setChar(p, '\0');
                            screenModel.setExtendedColor(p, (byte) 0);
                            screenModel.setHighlight(p, (byte) 0);
                            screenModel.setCharset(p, (byte) 0);
                        }

                        p = (p + 1) % bufLen;
                    }
                }
            }

        } else if (b == ORDER_SA) {
            if (i + 1 < data.length) {
                int t = data[i++] & 0xFF;
                byte v = data[i++];

                if (t == ATTR_FOREGROUND) {
                    activeColor = normalizeColor(v);
                    screenModel.setCurrentColor(activeColor);

                } else if (t == ATTR_HIGHLIGHTING) {
                    activeHighlight = v;
                    screenModel.setCurrentHighlight(activeHighlight);

                } else if (t == ATTR_CHAR_SET) {
                    activeCharset = v;
                    screenModel.setCurrentCharset(activeCharset);

                } else if (t == 0x00 && (v & 0xFF) == 0x00) {
                    // SA Reset All Attributes
                    activeColor = 0;
                    activeHighlight = 0;
                    activeCharset = 0;

                    screenModel.setCurrentColor((byte) 0);
                    screenModel.setCurrentHighlight((byte) 0);
                    screenModel.setCurrentCharset((byte) 0);
                }
            }

        } else if (b == ORDER_GE) {
            if (i < data.length) {
                byte val = data[i++];

                if ((val & 0xFF) == 0x4F) {
                    c = '|';
                } else {
                    c = EBCDIC_TO_APL[val & 0xFF];
                }

                screenModel.setChar(p, c);
                screenModel.setAttr(p, (byte) 0);
                screenModel.setExtendedColor(p, activeColor);
                screenModel.setHighlight(p, activeHighlight);
                screenModel.setCharset(p, CHARSET_APL);

                p = (p + 1) % bufLen;
                
                previousWasData = true;
            }

        } else {
            if (isFormatControlCode(b)) {
                c = decodeBufferCharacter(b, false);
            } else if (b == 0x4F) {
                c = '|';
            } else if ((activeCharset & 0xFF)
                    == (CHARSET_APL & 0xFF)) {
                c = EBCDIC_TO_APL[b];
            } else {
                c = EBCDIC_TO_ASCII[b];
            }

            screenModel.setChar(p, c);
            screenModel.setAttr(p, (byte) 0);
            screenModel.setExtendedColor(p, activeColor);
            screenModel.setHighlight(p, activeHighlight);
            screenModel.setCharset(p, activeCharset);

            p = (p + 1) % bufLen;
            
            previousWasData = true;
        }
    }
}

private static boolean isValidCharsetValue(int value) {
    return value == 0x00 || (value >= 0x40 && value <= 0xFE);
}

private static boolean isValidHighlightValue(int value) {
    return value == 0x00 || value == 0xF0 || value == 0xF1
            || value == 0xF2 || value == 0xF4;
}

private static boolean isValidColorValue(int value) {
    return value == 0x00 || (value >= 0xF0 && value <= 0xF7);
}

/** Validate an attribute pair before applying it to the presentation space. */
private static void validateExtendedAttribute(int type, int value, int order, int offset) {
    boolean isSA = order == ORDER_SA;
    // C2 is the standard Field Outlining extended field attribute.
    // This emulator does not yet render outlines, but it must accept and
    // safely ignore the attribute in SFE/MF rather than rejecting the stream.
    boolean supported = isSA
            ? (type == 0x00 || type == ATTR_FOREGROUND || type == ATTR_HIGHLIGHTING || type == ATTR_CHAR_SET)
            : (type == ATTR_FIELD || type == ATTR_FOREGROUND || type == ATTR_HIGHLIGHTING
                    || type == ATTR_CHAR_SET || type == 0xC2);

    if (!supported) {
        // Reserved or unimplemented attribute types are rejected, but the
        // documented PROG 750-755 descriptions do not assign this case a
        // specific number. Preserve it as an unnumbered program check.
        throw new DataStreamException(0, "Unsupported attr", order, offset, type);
    }

    if (type == ATTR_CHAR_SET && !isValidCharsetValue(value)) {
        throw new DataStreamException(751, "Bad charset", order, offset, value);
    }
    if (type == ATTR_HIGHLIGHTING && !isValidHighlightValue(value)) {
        throw new DataStreamException(753, "Bad highlight", order, offset, value);
    }
    if (type == ATTR_FOREGROUND && !isValidColorValue(value)) {
        throw new DataStreamException(753, "Bad color", order, offset, value);
    }
    if (type == 0x00 && (!isSA || value != 0x00)) {
        throw new DataStreamException(753, "Bad reset attr", order, offset, value);
    }
}

private static boolean isValidGECode(int value) {
    return value >= 0x40 && value <= 0xFE;
}

// Private-use Unicode markers keep 3270 format-control characters distinct
// from ordinary Unicode text (notably '?' versus EBCDIC SUB X'3F'). NUL
// remains Java '\0' because it is also the presentation-space null value.
private static final char FC_SUB = '\uE000';
private static final char FC_DUP = '\uE001';
private static final char FC_FM  = '\uE002';
private static final char FC_FF  = '\uE003';
private static final char FC_CR  = '\uE004';
private static final char FC_NL  = '\uE005';
private static final char FC_EM  = '\uE006';
private static final char FC_EO  = '\uE007';

private static boolean isFormatControlCode(int value) {
    switch (value & 0xFF) {
        case 0x00: case 0x3F: case 0x1C: case 0x1E:
        case 0x0C: case 0x0D: case 0x15: case 0x19: case 0xFF:
            return true;
        default:
            return false;
    }
}

/** Convert a host EBCDIC data byte into its presentation-space representation. */
private static char decodeBufferCharacter(int value, boolean apl) {
    value &= 0xFF;
    switch (value) {
        case 0x00: return '\0';
        case 0x3F: return FC_SUB;
        case 0x1C: return FC_DUP;
        case 0x1E: return FC_FM;
        case 0x0C: return FC_FF;
        case 0x0D: return FC_CR;
        case 0x15: return FC_NL;
        case 0x19: return FC_EM;
        case 0xFF: return FC_EO;
        default: return apl ? EBCDIC_TO_APL[value] : EBCDIC_TO_ASCII[value];
    }
}

/** Return the original EBCDIC byte for an internal format-control marker. */
private static int formatControlByte(char ch) {
    switch (ch) {
        case FC_SUB: return 0x3F;
        case FC_DUP: return 0x1C;
        case FC_FM:  return 0x1E;
        case FC_FF:  return 0x0C;
        case FC_CR:  return 0x0D;
        case FC_NL:  return 0x15;
        case FC_EM:  return 0x19;
        case FC_EO:  return 0xFF;
        default: return -1;
    }
}

private static int encodeBufferCharacter(char ch) {
    if (ch == '\0') return 0x00;
    int controlByte = formatControlByte(ch);
    if (controlByte >= 0) return controlByte;
    if (ch < 256) {
        int encoded = ASCII_TO_EBCDIC[ch] & 0xFF;
        return encoded != 0 ? encoded : 0x40;
    }
    return 0x40;
}

private byte normalizeColor(byte raw) {
	if (raw >= (byte) 0xF1 && raw <= (byte) 0xF7)
		return (byte) (raw - 0xF0);
	return raw;
}
	
private void sendReadBuffer() {
    try {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        baos.write(lastAID & 0xFF);

        int cPos = screenModel.getCursorPos();
        byte[] addr = encode3270Address(cPos);
        baos.write(addr[0]);
        baos.write(addr[1]);

        int size = screenModel.getSize();

        byte[] attrs = screenModel.getAttributes();
        char[] chars = screenModel.getBuffer();
        byte[] colors = screenModel.getExtendedColors();
        byte[] highlights = screenModel.getHighlight();
        byte[] charsets = screenModel.getCharsets();

        // Current SA state in the outgoing data stream
        byte runningColor = 0;
        byte runningHighlight = 0;
        byte runningCharset = 0;

        for (int i = 0; i < size; i++) {

            if (screenModel.isFieldStart(i)) {
                byte a = attrs[i];
                byte c = colors[i];
                byte h = highlights[i];
                byte cs = charsets[i];

                // IMPORTANT:
                // Do not reset running SA state here.
                // SA state persists across field boundaries.

                if (currentReplyMode == ReplyMode.CHARACTER
                        && (c != 0 || h != 0 || cs != 0)) {

                    // Extended field attribute cell
                    baos.write(ORDER_SFE);

                    int count = 1;
                    if (c != 0) count++;
                    if (h != 0) count++;
                    if (cs != 0) count++;

                    baos.write(count);

                    // Basic field attribute
                    baos.write(ATTR_FIELD);
                    baos.write(a);

                    // Foreground color
                    if (c != 0) {
                        baos.write(ATTR_FOREGROUND);
                        baos.write(c);
                    }

                    // Highlighting
                    if (h != 0) {
                        baos.write(ATTR_HIGHLIGHTING);
                        baos.write(h);
                    }

                    // Character set
                    if (cs != 0) {
                        baos.write(ATTR_CHAR_SET);
                        baos.write(cs);
                    }

                } else {
                    // Standard field attribute cell
                    baos.write(ORDER_SF);
                    baos.write(a);
                }

            } else {

                // Character data
                if (currentReplyMode == ReplyMode.CHARACTER) {
                    byte c = colors[i];
                    byte h = highlights[i];
                    byte cs = charsets[i];

                    // Color SA
                    if (c != runningColor) {
                        baos.write(ORDER_SA);
                        baos.write(ATTR_FOREGROUND);
                        baos.write(c);
                        runningColor = c;
                    }

                    // Highlight SA
                    if (h != runningHighlight) {
                        baos.write(ORDER_SA);
                        baos.write(ATTR_HIGHLIGHTING);
                        baos.write(h);
                        runningHighlight = h;
                    }

                    // Charset SA
                    if (cs != runningCharset) {
                        baos.write(ORDER_SA);
                        baos.write(ATTR_CHAR_SET);
                        baos.write(cs);
                        runningCharset = cs;
                    }
                }

                // Encode the character
                char ch = chars[i];
                byte ebcdicByte = 0;
                byte cs = charsets[i];

                int controlByte = formatControlByte(ch);
                if (controlByte >= 0) {
                    ebcdicByte = (byte) controlByte;

                } else if (cs == CHARSET_APL) {
                    // Reverse lookup in EBCDIC_TO_APL
                    for (int k = 0; k < 256; k++) {
                        if (EBCDIC_TO_APL[k] == ch) {
                            ebcdicByte = (byte) k;
                            break;
                        }
                    }

                    if (ebcdicByte == 0)
                        ebcdicByte = (byte) 0x40;

                } else {
                    if (ch < 256) {
                        ebcdicByte = ASCII_TO_EBCDIC[ch];
                    } else {
                        ebcdicByte = (byte) 0x40;
                    }
                }

                if (ebcdicByte != 0) {
                    baos.write(ebcdicByte);
                } else {
                    baos.write(0x00);
                }
            }
        }

        sendData(baos.toByteArray());
        keyboardLocked = true;
        updateStatusBar();

    } catch (IOException e) {
        e.printStackTrace();
    }
}

	private void sendReadBufferOlder() {
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			baos.write((byte) lastAID);

			int cPos = screenModel.getCursorPos();
			byte[] addr = encode3270Address(cPos);
			baos.write(addr[0]);
			baos.write(addr[1]);

			int size = screenModel.getSize();
			byte[] attrs = screenModel.getAttributes();
			char[] chars = screenModel.getBuffer();
			byte[] colors = screenModel.getExtendedColors();
			byte[] highlights = screenModel.getHighlight();
			byte[] charsets = screenModel.getCharsets(); // Get Charsets

			// Track running state for SA orders (Only used in Character Mode)
			byte runningColor = 0;
			byte runningHighlight = 0;
			byte runningCharset = 0; // Track Charset

			for (int i = 0; i < size; i++) {
				if (screenModel.isFieldStart(i)) {
					byte a = attrs[i];
					byte c = colors[i];
					byte h = highlights[i];
					byte cs = charsets[i]; // Field Charset

					// Field Start always resets running character attributes
					runningColor = 0;
					runningHighlight = 0;

					if (currentReplyMode == ReplyMode.CHARACTER && (c != 0 || h != 0 || cs != 0)) {
						// --- EXTENDED MODE: Use SFE (0x29) ---
						baos.write(ORDER_SFE);

						// Calculate count: Basic(1) + Color?(1) + Highlight?(1)
						int count = 1;
						if (c != 0)
							count++;
						if (h != 0)
							count++;
						if (cs != 0)
							count++; // Add Charset count
						baos.write(count);

						// 1. Basic Attribute (Type 0xC0)
						baos.write(0xC0);
						baos.write(a);

						// 2. Extended Color (Type 0x42)
						if (c != 0) {
							baos.write(ATTR_FOREGROUND);
							baos.write(c);
						}

						// 3. Extended Highlight (Type 0x41)
						if (h != 0) {
							baos.write(ATTR_HIGHLIGHTING);
							baos.write(h);
						}

						// 4. Character Set (Type 0x43)
						if (cs != 0) {
							baos.write(ATTR_CHAR_SET);
							baos.write(cs);
						}
					} else {
						// --- STANDARD MODE: Use SF (0x1D) ---
						baos.write(ORDER_SF);
						baos.write(a);
					}
				} else {
					// --- DATA CONTENT ---
					if (currentReplyMode == ReplyMode.CHARACTER) {
						byte c = colors[i];
						byte h = highlights[i];
						byte cs = charsets[i];

						// Inject SA (Set Attribute 0x28) if color changes from running state
						if (c != runningColor) {
							baos.write(ORDER_SA);
							baos.write(ATTR_FOREGROUND);
							baos.write(c);
							runningColor = c;
						}

						// Inject SA if highlight changes
						if (h != runningHighlight) {
							baos.write(ORDER_SA);
							baos.write(ATTR_HIGHLIGHTING);
							baos.write(h);
							runningHighlight = h;
						}

						// FIX: Preserve Character Set changes (e.g. APL)
						if (cs != runningCharset) {
							baos.write(ORDER_SA);
							baos.write(ATTR_CHAR_SET); // 0x43
							baos.write(cs);
							runningCharset = cs;
						}
					}

					// Write the character
					char ch = chars[i];
					byte ebcdicByte = 0;
					byte cs = charsets[i];
					/*
					 * if (ch == '\0') baos.write(0x00); else if (ch < 256 && ASCII_TO_EBCDIC[ch] !=
					 * 0) baos.write(ASCII_TO_EBCDIC[ch]); else baos.write(0x40);
					 */
					int controlByte = formatControlByte(ch);
					if (controlByte >= 0) {
						ebcdicByte = (byte) controlByte;
					} else if (cs == CHARSET_APL) {
						// Reverse lookup in EBCDIC_TO_APL table
						// (Optimization: You could build a reverse map static array for speed)
						// (But, why waste 64k on a mostly empty table?)
						for (int k = 0; k < 256; k++) {
							if (EBCDIC_TO_APL[k] == ch) {
								ebcdicByte = (byte) k;
								break;
							}
						}
						// ebcdicByte = EBCDIC.APL_TO_EBCDIC[ch];
						if (ebcdicByte == 0)
							ebcdicByte = (byte) 0x40; // Fallback
					} else {
						// Standard ASCII/Unicode -> EBCDIC
						if (ch < 256)
							ebcdicByte = ASCII_TO_EBCDIC[ch];
						else
							ebcdicByte = (byte) 0x40; // Unknown
					}

					if (ebcdicByte != 0)
						baos.write(ebcdicByte);
					else
						baos.write(0x00); // Nulls are 0x00
				}
			}

			sendData(baos.toByteArray());
			keyboardLocked = true;
			updateStatusBar();

		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	//here
	public void sendAID(int aid) {
		sendAID(aid, false);
	}

	/**
	 * @param includeProtected  IBM GA23-0059: false = Read Modified (only
	 *        unprotected fields with MDT set — normal AID-key behavior).
	 *        true = Read Modified All (every field with MDT set, protected
	 *        or not — used only when the host explicitly issues command
	 *        0x6E, never on a plain user keystroke).
	 */
	public void sendAID(int aid, boolean includeProtected) {
		// FIX: Normalize to unsigned 0-255 to handle signed byte promotion
		// 0xF8 as a byte is -8. We need it to be 248 to match the constants.
		int cleanAid = aid & 0xFF;
		
	    // === SCROLL-BACK INTERCEPTION (on-screen keyboard panel) ===
	    // ModernKeyboardPanel calls sendAID() directly; it never goes
	    // through keyPressed().  Intercept here before anything is sent.
	    if (dataStreamDebugger != null && dataStreamDebugger.isDebugMode()) {
	        if (cleanAid == (scrollBackAid & 0xFF)) {
	            scrollBackManager.scrollBack();
	            return;                         // do NOT send to host
	        }
	        if (cleanAid == (scrollForwardAid & 0xFF) && scrollBackManager.isScrollMode()) {
	            scrollBackManager.scrollForward();
	            return;                         // do NOT send to host
	        }
	        
	        // Clear — exit scroll mode without sending to host.
	        // The on-screen Clear button lands here directly.  The physical
	        // keyboard path is caught earlier in keyPressed() via the keyMap
	        // lookup, so it never reaches sendAID(), but this catches the
	        // on-screen panel button regardless of which physical key is mapped.
	        if (cleanAid == (AID_CLEAR & 0xFF) && scrollBackManager.isScrollMode()) {
	            scrollBackManager.forceExit();
	            return;                         // do NOT send to host
	        }
	    }

		lastAID = cleanAid; // Update lastAID with clean value too

		int cPos = screenModel.getCursorPos();
		streamRecorder.stagePreSend(screenModel, cleanAid, includeProtected);
		keyboardLocked = true;
		updateStatusBar();
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			
			// AIDs that never carry buffer data
			if (aid == AID_CLEAR || aid == AID_PA1 || aid == AID_PA2 || aid == AID_PA3
			        || aid == AID_SYSREQ) {
			    baos.write(aid);
			    // optional: still send cursor for some hosts, but NEVER field data
			    sendData(baos.toByteArray());   // just the one-byte AID
			    return;
			}
			
			baos.write((byte) cleanAid);
			baos.write(encode3270Address(cPos)[0]);
			baos.write(encode3270Address(cPos)[1]);

			if (cleanAid == AID_CLEAR)
				resetReplyModeToDefault();

			// 2. CRITICAL FIX: Handle Non-Contiguous AID Ranges
			// PF1-PF9 are 0xF1-0xF9 (241-249)
			// PF10-PF12 are 0x7A-0x7C (122-124)
			boolean isPF1_9 = (cleanAid >= AID_PF1 && cleanAid <= AID_PF9);
			boolean isPF10_12 = (cleanAid >= AID_PF10 && cleanAid <= AID_PF12);
			boolean isPF13_24 = (cleanAid >= (AID_PF13 & 0xFF) && cleanAid <= (AID_PF24 & 0xFF));

			boolean isReadMod = (cleanAid == AID_ENTER || isPF1_9 || isPF10_12 || isPF13_24 || cleanAid == AID_PA1
					|| cleanAid == AID_PA2 || cleanAid == AID_PA3 || cleanAid == AID_CLEAR);

			if (isReadMod) {
				if (cleanAid == AID_ENTER || isPF1_9 || isPF10_12 || isPF13_24) {
					int screenSize = screenModel.getSize();

					// --- FIX: Detect Formatted vs Unformatted Screen ---
					boolean isFormatted = false;
					for (int i = 0; i < screenSize; i++) {
						if (screenModel.isFieldStart(i)) {
							isFormatted = true;
							break;
						}
					}
					
					if (isFormatted) {
					    int size = screenModel.getSize();

					    for (int i = 0; i < size; i++) {
					        if (!screenModel.isFieldStart(i))
					            continue;
					        if ((screenModel.getAttr(i) & 0x01) == 0)          // MDT not set
					            continue;
					        if (!includeProtected && screenModel.isProtected(i))
					            continue;

					        // Field runs from (i+1) to the byte before the next field attribute
					        int nextField = screenModel.findNextField(i);
					        int fieldLen  = (nextField - i + size) % size;     // includes the attribute byte
					        if (fieldLen <= 1)
					            continue;                                      // attribute only, no data
					        
					        int dataStart = (i + 1) % size;                 // ALWAYS attr+1
				            int dataLen   = fieldLen - 1;

				            // Collect only non-null characters (GA23-0059-4 null suppression)
				            ByteArrayOutputStream fieldData = new ByteArrayOutputStream();
				            int pos = dataStart;
				            for (int k = 0; k < dataLen; k++) {
				                if (!screenModel.isFieldStart(pos)) {
				                    char c = screenModel.getChar(pos);
				                    if (c != '\0') {
                                        fieldData.write(encodeBufferCharacter(c));
                                    }
				                    // nulls are omitted
				                }
				                pos = (pos + 1) % size;
				            }

				            byte[] chars = fieldData.toByteArray();
				            if (chars.length == 0)
				                continue;                                   // all nulls
				            
				            baos.write(ORDER_SBA);
				            byte[] addr = encode3270Address(dataStart);     // attr+1
				            baos.write(addr[0]);
				            baos.write(addr[1]);
				            baos.write(chars);
/*
					        int dataFirst = (i + 1) % size;                    // first data position
					        int dataLast  = (i + fieldLen - 1) % size;         // last data position

					        // ---- find first non-NUL ----
					        int start = dataFirst;
					        int remain = fieldLen - 1;
					        while (remain > 0 && screenModel.getChar(start) == '\0') {
					            start = (start + 1) % size;
					            remain--;
					        }
					        if (remain == 0)
					            continue;                                      // field is entirely NUL

					        // ---- find last non-NUL ----
					        int end = dataLast;
					        int len = remain;                                  // still counts from 'start'
					        while (len > 0 && screenModel.getChar(end) == '\0') {
					            end = (end - 1 + size) % size;
					            len--;
					        }

					        // ---- emit SBA + data ----
					        // 11/13/26 debug:
					        System.out.printf("RM fieldStart=%d dataStart=%d dataEnd=%d len=%d nextField=%d%n",
					        	    i, start, end, len, nextField);
					        baos.write(ORDER_SBA);
					        byte[] addr = encode3270Address(start);
					        baos.write(addr[0]);
					        baos.write(addr[1]);

					        int pos = start;
					        for (int k = 0; k < len; k++) {
					            if (!screenModel.isFieldStart(pos)) {
					                char c = screenModel.getChar(pos);
					                if (c == '\0') {
					                    baos.write(0x40);                      // embedded NUL → space
					                } else {
                                baos.write(encodeBufferCharacter(c));
                            }
					            }
					            pos = (pos + 1) % size;
					        }
					        */
					    }
					}
				} else {
				    // Unformatted screen – send buffer contents with null suppression
				    int size = screenModel.getSize();

				    // Find first and last non-NUL so we can suppress leading/trailing nulls
				    int first = -1, last = -1;
				    for (int i = 0; i < size; i++) {
				        if (screenModel.getChar(i) != '\0') {
				            if (first < 0) first = i;
				            last = i;
				        }
				    }

				    if (first >= 0) {
				        for (int i = first; i <= last; i++) {
				            char c = screenModel.getChar(i);
				            if (c != '\0') {
                                baos.write(encodeBufferCharacter(c));
                            }
				        }
				    }
				}
				/*	
					if (isFormatted) {
						// --- EXISTING LOGIC: Formatted Screen (Fields) ---
						boolean extended = (currentReplyMode == ReplyMode.EXTENDED_FIELD);
						for (int i = 0; i < screenSize; i++) {
							// IBM GA23-0059: Read Modified returns only unprotected (input) fields.
							// Protected fields with MDT set are host-placed data, not user input;
							// sending them causes ISPF/XEDIT screen input error (e.g. error code 23).
							// Read Modified All (includeProtected=true) returns every MDT field.
							
							if (screenModel.isFieldStart(i) && (screenModel.getAttr(i) & 0x01) != 0
									&& (includeProtected || !screenModel.isProtected(i))) {
								
								int fieldStart = i;
								int end = screenModel.findNextField(i);

								// Find data bounds
								int dataStart = fieldStart + 1;

								while (dataStart < end && screenModel.getChar(dataStart) == '\0')
									dataStart++;
								int dataEnd = end - 1;
								while (dataEnd > fieldStart && (screenModel.getChar(dataEnd) == '\0'))
									// Fix: Don't trim spaces: || screenModel.getChar(dataEnd) == ' '))
									dataEnd--;

								if (dataStart <= dataEnd) {
									baos.write(ORDER_SBA);
									byte[] addr = encode3270Address(dataStart);
									baos.write(addr[0]);
									baos.write(addr[1]);

									for (int j = dataStart; j <= dataEnd; j++) {
										if (!screenModel.isFieldStart(j)) {
											char c = screenModel.getChar(j);
											if (c != '\0') {
												if (c < 256 && ASCII_TO_EBCDIC[c] != 0)
													baos.write(ASCII_TO_EBCDIC[c]);
												else
													baos.write(0x40);
											}
										}
									}
								}
							}
			
							if (screenModel.isFieldStart(i) && (screenModel.getAttr(i) & 0x01) != 0
							        && (includeProtected || !screenModel.isProtected(i))) {

							    int fieldStart = i;
							    int size = screenModel.getSize();          // 1920
							    int nextField = screenModel.findNextField(i);

							    // Length of this field (circular)
							    int fieldLen = (nextField - fieldStart + size) % size;
							    if (fieldLen == 0) fieldLen = size;       // whole screen is one field

							    // First data position (skip the attribute byte itself)
							    int dataStart = (fieldStart + 1) % size;

							    // Last data position
							    int dataEnd = (fieldStart + fieldLen - 1) % size;

							    // Trim leading NULs
							    int pos = dataStart;
							    int trimmedLen = fieldLen - 1;            // already skipped attr
							    while (trimmedLen > 0 && screenModel.getChar(pos) == '\0') {
							        pos = (pos + 1) % size;
							        trimmedLen--;
							    }
							    dataStart = pos;

							    // Trim trailing NULs
							    pos = dataEnd;
							    while (trimmedLen > 0 && screenModel.getChar(pos) == '\0') {
							        pos = (pos - 1 + size) % size;
							        trimmedLen--;
							    }
							    dataEnd = pos;

							    if (trimmedLen > 0) {
							        baos.write(ORDER_SBA);
							        byte[] addr = encode3270Address(dataStart);
							        baos.write(addr[0]);
							        baos.write(addr[1]);

							        // Emit the characters in order, handling wrap if necessary
							        pos = dataStart;
							        for (int k = 0; k < trimmedLen; k++) {
							            if (!screenModel.isFieldStart(pos)) {
							                char c = screenModel.getChar(pos);
							                if (c != '\0') {
							                    if (c < 256 && ASCII_TO_EBCDIC[c] != 0)
							                        baos.write(ASCII_TO_EBCDIC[c]);
							                    else
							                        baos.write(0x40);
							                }
							            }
							            pos = (pos + 1) % size;
							        }
							    }
							}
						}
					} else {
						// --- NEW LOGIC: Unformatted Screen (Raw Buffer) ---
						// If the screen was cleared (e.g. by AID_CLEAR), there are no fields.
						// We must send the raw buffer contents (excluding nulls) to satisfy hosts
						// like z/VM that expect data packets for console input.
						for (int i = 0; i < screenSize; i++) {
							char c = screenModel.getChar(i);
							if (c != '\0') {
								baos.write(encodeBufferCharacter(c));
							}
						}
					}
					*/
				//}
				
			}
			sendData(baos.toByteArray());
		} catch (IOException e) {
		}
		terminalPanel.repaint();
	}
	//here
/*
	public void sendAID(int aid) {
		// FIX: Normalize to unsigned 0-255 to handle signed byte promotion
		// 0xF8 as a byte is -8. We need it to be 248 to match the constants.
		int cleanAid = aid & 0xFF;
		
	    // === SCROLL-BACK INTERCEPTION (on-screen keyboard panel) ===
	    // ModernKeyboardPanel calls sendAID() directly; it never goes
	    // through keyPressed().  Intercept here before anything is sent.
	    if (dataStreamDebugger != null && dataStreamDebugger.isDebugMode()) {
	        if (cleanAid == (scrollBackAid & 0xFF)) {
	            scrollBackManager.scrollBack();
	            return;                         // do NOT send to host
	        }
	        if (cleanAid == (scrollForwardAid & 0xFF) && scrollBackManager.isScrollMode()) {
	            scrollBackManager.scrollForward();
	            return;                         // do NOT send to host
	        }
	        
	        // Clear — exit scroll mode without sending to host.
	        // The on-screen Clear button lands here directly.  The physical
	        // keyboard path is caught earlier in keyPressed() via the keyMap
	        // lookup, so it never reaches sendAID(), but this catches the
	        // on-screen panel button regardless of which physical key is mapped.
	        if (cleanAid == (AID_CLEAR & 0xFF) && scrollBackManager.isScrollMode()) {
	            scrollBackManager.forceExit();
	            return;                         // do NOT send to host
	        }
	    }

		lastAID = cleanAid; // Update lastAID with clean value too

		int cPos = screenModel.getCursorPos();
		keyboardLocked = true;
		updateStatusBar();
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			baos.write((byte) cleanAid);
			baos.write(encode3270Address(cPos)[0]);
			baos.write(encode3270Address(cPos)[1]);

			if (cleanAid == AID_CLEAR)
				resetReplyModeToDefault();

			// 2. CRITICAL FIX: Handle Non-Contiguous AID Ranges
			// PF1-PF9 are 0xF1-0xF9 (241-249)
			// PF10-PF12 are 0x7A-0x7C (122-124)
			boolean isPF1_9 = (cleanAid >= AID_PF1 && cleanAid <= AID_PF9);
			boolean isPF10_12 = (cleanAid >= AID_PF10 && cleanAid <= AID_PF12);
			boolean isPF13_24 = (cleanAid >= (AID_PF13 & 0xFF) && cleanAid <= (AID_PF24 & 0xFF));

			boolean isReadMod = (cleanAid == AID_ENTER || isPF1_9 || isPF10_12 || isPF13_24 || cleanAid == AID_PA1
					|| cleanAid == AID_PA2 || cleanAid == AID_PA3 || cleanAid == AID_CLEAR);

			if (isReadMod) {
				if (cleanAid == AID_ENTER || isPF1_9 || isPF10_12 || isPF13_24) {
					int screenSize = screenModel.getSize();

					// --- FIX: Detect Formatted vs Unformatted Screen ---
					boolean isFormatted = false;
					for (int i = 0; i < screenSize; i++) {
						if (screenModel.isFieldStart(i)) {
							isFormatted = true;
							break;
						}
					}

					if (isFormatted) {
						// --- EXISTING LOGIC: Formatted Screen (Fields) ---
						boolean extended = (currentReplyMode == ReplyMode.EXTENDED_FIELD);
						for (int i = 0; i < screenSize; i++) {
							// Find modified fields
							if (screenModel.isFieldStart(i) && (screenModel.getAttr(i) & 0x01) != 0) {
								int fieldStart = i;
								int end = screenModel.findNextField(i);

								// Find data bounds
								int dataStart = fieldStart + 1;

								while (dataStart < end && screenModel.getChar(dataStart) == '\0')
									dataStart++;
								int dataEnd = end - 1;
								while (dataEnd > fieldStart && (screenModel.getChar(dataEnd) == '\0'))
									// Fix: Don't trim spaces: || screenModel.getChar(dataEnd) == ' '))
									dataEnd--;

								if (dataStart <= dataEnd) {
									baos.write(ORDER_SBA);
									byte[] addr = encode3270Address(dataStart);
									baos.write(addr[0]);
									baos.write(addr[1]);

									for (int j = dataStart; j <= dataEnd; j++) {
										if (!screenModel.isFieldStart(j)) {
											char c = screenModel.getChar(j);
											if (c != '\0') {
												if (c < 256 && ASCII_TO_EBCDIC[c] != 0)
													baos.write(ASCII_TO_EBCDIC[c]);
												else
													baos.write(0x40);
											}
										}
									}
								}
							}
						}
					} else {
						// --- NEW LOGIC: Unformatted Screen (Raw Buffer) ---
						// If the screen was cleared (e.g. by AID_CLEAR), there are no fields.
						// We must send the raw buffer contents (excluding nulls) to satisfy hosts
						// like z/VM that expect data packets for console input.
						for (int i = 0; i < screenSize; i++) {
							char c = screenModel.getChar(i);
							if (c != '\0') {
								baos.write(encodeBufferCharacter(c));
							}
						}
					}
				}
			}
			sendData(baos.toByteArray());
		} catch (IOException e) {
		}
		terminalPanel.repaint();
	}
*/
	private void eraseAllUnprotected() {
		int size = screenModel.getSize();
		for (int i = 0; i < size; i++) {
			if (screenModel.isFieldStart(i))
				screenModel.setAttr(i, (byte) (screenModel.getAttr(i) & ~0x01));
			else if (!screenModel.isProtected(i)) {
				screenModel.setChar(i, '\0');
				screenModel.setExtendedColor(i, (byte) 0);
				screenModel.setHighlight(i, (byte) 0);
			}
		}
		if (!programCheckLatched)
			keyboardLocked = false;
		terminalPanel.repaint();
		updateStatusBar();
	}

	private void processWSF(byte[] data, int offset) {
		int i = offset;
		while (i + 2 < data.length) {
			int length = ((data[i] & 0xFF) << 8) | (data[i + 1] & 0xFF);
			if (length < 3 || i + length > data.length)
				break;

			int sfid = data[i + 2] & 0xFF;
			if (sfid == 0x01) {
				if (i + 4 < data.length)
					sendQueryResponse();
			} else if (sfid == SFID_DATA_CHAIN)
				handleDataChain(data, i, length);
			else if (sfid == SFID_SET_REPLY_MODE)
				handleSetReplyModeSF(data, i, length);
			else if (sfid == SFID_DEST_ORIGIN)
				handleServiceRequest(data, i, length);

			i += length;
		}
	}

	private void handleSetReplyModeSF(byte[] sfBuf, int offset, int len) {
		// Structure: Length(2) + SFID(1) + Partition(1) + Mode(1) + Attrs(...)
		// offset points to Length MSB based on processWSF call logic.
		if (len < 5 || offset + 4 >= sfBuf.length)
			return;

		byte mode = sfBuf[offset + 4];

		switch (mode) {
		case 0x00:
			currentReplyMode = ReplyMode.FIELD;
			break;
		case 0x01:
			currentReplyMode = ReplyMode.EXTENDED_FIELD;
			break;
		case 0x02:
			currentReplyMode = ReplyMode.CHARACTER;
			break;
		default:
			currentReplyMode = ReplyMode.FIELD;
			break;
		}
	}

	private void resetReplyModeToDefault() {
		currentReplyMode = ReplyMode.FIELD;
		replyModeFlags = 0;
	}

	/**
	 * Handles inbound Destination/Origin requests (Host -> PC). Dispatches based on
	 * Keywords: "AI", "EMU", "CLIP", etc.
	 */
	private void handleServiceRequest(byte[] data, int offset, int length) {
		if (length < 8)
			return;

		// 1. Extract the Target ID
		int targetID = ((data[offset + 6] & 0xFF) << 8) | (data[offset + 7] & 0xFF);

		if (targetID == AI_SERVICE_ID) {
			// 2. Extract Payload (EBCDIC -> ASCII String)
			int payloadLen = length - 8;
			if (payloadLen <= 0)
				return;

			StringBuilder sb = new StringBuilder();
			for (int k = 0; k < payloadLen; k++) {
				int ebcdicChar = data[offset + 8 + k] & 0xFF;
				char c = EBCDIC_TO_ASCII[ebcdicChar];
				sb.append(c != '\0' ? c : ' ');
			}

			String rawRequest = sb.toString().trim();

			// 3. Dispatch Logic
			// Format: KEYWORD <SPACE> DATA
			String[] parts = rawRequest.split("\\s+", 2);
			String keyword = parts[0].toUpperCase();
			String params = (parts.length > 1) ? parts[1] : "";

			switch (keyword) {
			case "AI":
				// Run AI tasks in a background thread (Slow)
				handleAIRequest(targetID, params);
				break;

			case "EMU":
				// Run Emulator commands immediately (Fast)
				handleEmulatorCommand(targetID, params);
				break;

			case "PING":
				sendBridgeResponse(targetID, "PONG");
				break;

			default:
				sendBridgeResponse(targetID, "ERR: Unknown Keyword '" + keyword + "'. Supported: AI, EMU, PING");
				break;
			}
		}
	}

	/**
	 * Handles "AI <Prompt>" requests asynchronously.
	 */
	private void handleAIRequest(int targetID, String prompt) {
		if (prompt.isEmpty()) {
			sendBridgeResponse(targetID, "ERR: AI prompt cannot be empty.");
			return;
		}

		new Thread(() -> {
			String responseText;
			try {
				// Call the existing AIManager
				responseText = com.tn3270.ai.AIManager.getInstance().ask(prompt);
				if (responseText == null)
					responseText = "ERR: No response from AI provider.";
			} catch (Exception e) {
				responseText = "ERR: AI Exception - " + e.getMessage();
			}
			sendBridgeResponse(targetID, responseText);
		}).start();
	}

	/**
	 * Handles "EMU <Command>" requests synchronously.
	 */
	private void handleEmulatorCommand(int targetID, String command) {
		String response;
		String cmdUpper = command.toUpperCase();

		switch (cmdUpper) {
		case "GET_VERSION":
			response = "TN3270-AI Emulator v1.0.0 (Java)";
			break;

		case "GET_CURSOR":
			int pos = screenModel.getCursorPos();
			int row = pos / screenModel.getCols();
			int col = pos % screenModel.getCols();
			response = "ROW=" + row + " COL=" + col;
			break;

		case "GET_SCREEN_SIZE":
			response = screenModel.getRows() + "x" + screenModel.getCols();
			break;

		case "BEEP":
			java.awt.Toolkit.getDefaultToolkit().beep();
			response = "OK";
			break;

		case "COPY_CLIPBOARD":
			// Example: Host tells emulator to copy current selection to system clipboard
			copySelection();
			response = "OK: Selection copied";
			break;

		default:
			response = "ERR: Unknown EMU command '" + command + "'";
			break;
		}
		sendBridgeResponse(targetID, response);
	}

	private void sendBridgeResponse(int serviceID, String text) {
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();

			byte[] asciiBytes = text.getBytes(StandardCharsets.UTF_8);
			int totalLen = 8 + asciiBytes.length;

			// Length
			baos.write((totalLen >> 8) & 0xFF);
			baos.write(totalLen & 0xFF);

			// SFID (0x0F) + Type (0x02)
			baos.write(SFID_DEST_ORIGIN);
			baos.write(0x02);

			// INCTRL (0x00 for inbound) + Reserved
			baos.write(0x00);
			baos.write(0x00);

			// ID (Echo back the ID)
			baos.write((serviceID >> 8) & 0xFF);
			baos.write(serviceID & 0xFF);

			// Data (ASCII -> EBCDIC)
			for (byte b : asciiBytes) {
				char c = (char) b;
				if (c < 256 && ASCII_TO_EBCDIC[c] != 0) {
					baos.write(ASCII_TO_EBCDIC[c]);
				} else {
					baos.write(0x40);
				}
			}

			sendStructuredFieldResponse(baos.toByteArray());
		} catch (IOException e) {
			logger.severe("Failed to send Bridge response: " + e.getMessage());
		}
	}

	/**
	 * Handles inbound Destination/Origin Structured Fields (Host -> PC). Checks if
	 * the ID matches our AI Service and processes the prompt.
	 */
	private void handleAiServiceRequest(byte[] data, int offset, int length) {
		// Structure per Appendix B, Page B-9:
		// Offset 0-1: Length
		// Offset 2: SFID (0x0F)
		// Offset 3: Subtype (0x02) - Implied by PDF X'0F02' header description
		// Offset 4: INCTRL (Flags)
		// Offset 5: Reserved
		// Offset 6-7: Destination/Origin ID
		// Offset 8+: Data

		if (length < 8)
			return;

		// 1. Extract the Target ID (Bytes 6 and 7)
		int targetID = ((data[offset + 6] & 0xFF) << 8) | (data[offset + 7] & 0xFF);

		// 2. Check if it matches our advertised AI Service ID
		if (targetID == AI_SERVICE_ID) {

			// 3. Extract the Prompt (Payload)
			// Payload starts at offset + 8
			int payloadLen = length - 8;
			if (payloadLen > 0) {
				StringBuilder promptBuilder = new StringBuilder();
				for (int k = 0; k < payloadLen; k++) {
					// Read EBCDIC byte
					int ebcdicChar = data[offset + 8 + k] & 0xFF;
					// Convert to ASCII
					char c = EBCDIC_TO_ASCII[ebcdicChar];
					// Handle nulls/unmapped chars if necessary, usually just append
					if (c != '\0')
						promptBuilder.append(c);
					else
						promptBuilder.append(' ');
				}

				String prompt = promptBuilder.toString().trim();

				// 4. Call the AI Service
				// We run this in a separate thread to avoid blocking the ReaderThread
				// (though for FULLSCR blocking requests, the host is waiting anyway).
				new Thread(() -> {
					String responseText;
					try {
						// Call your AIManager.
						// Assuming AIManager has a method 'ask' or 'processRequest'.
						// If your AIManager is UI-based, you might need a headless method.
						responseText = AIManager.getInstance().ask(prompt);

						if (responseText == null)
							responseText = "Error: No response from AI.";

					} catch (Exception e) {
						responseText = "Error processing AI request: " + e.getMessage();
					}

					// 5. Send the Response back to the Host
					sendAiResponse(targetID, responseText);
				}).start();
			}
		}
	}

	/**
	 * Sends a Destination/Origin Structured Field Response (PC -> Host).
	 * Encapsulates the text in EBCDIC and wraps it in the correct SF headers.
	 */
	private void sendAiResponse(int serviceID, String text) {
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();

			// --- Build the Structured Field Content ---

			// Calculate total length:
			// Header = 8 bytes (Len(2) + SFID(1) + Type(1) + Flags(2) + ID(2))
			// Payload = text length
			byte[] asciiBytes = text.getBytes(StandardCharsets.UTF_8);
			int totalLen = 8 + asciiBytes.length;

			// 1. Length (2 bytes)
			baos.write((totalLen >> 8) & 0xFF);
			baos.write(totalLen & 0xFF);

			// 2. SFID (0x0F) and Type (0x02)
			baos.write(SFID_DEST_ORIGIN);
			baos.write(0x02);

			// 3. Flags (2 bytes)
			// INCTRL applies to outbound (Host->PC), so we send 0x00 for inbound.
			baos.write(0x00);
			baos.write(0x00);

			// 4. Origin ID (2 bytes) - Echoing back our ID
			baos.write((serviceID >> 8) & 0xFF);
			baos.write(serviceID & 0xFF);

			// 5. Data (Convert ASCII String to EBCDIC)
			for (byte b : asciiBytes) {
				char c = (char) b;
				if (c < 256 && ASCII_TO_EBCDIC[c] != 0) {
					baos.write(ASCII_TO_EBCDIC[c]);
				} else {
					baos.write(0x40); // Space/Unknown
				}
			}

			// --- Send Packet ---
			// sendStructuredFieldResponse wraps this data in AID 0x88 (SF) + IAC/EOR
			sendStructuredFieldResponse(baos.toByteArray());

		} catch (IOException e) {
			logger.severe("Failed to send AI response: " + e.getMessage());
		}
	}

	private void sendQueryResponse() {
	    try {
	        ByteArrayOutputStream baos = new ByteArrayOutputStream();
	        int rows = screenModel.getAlternateRows();
	        int cols = screenModel.getAlternateCols();

	        // ---------------------------------------------------------------------
	        // Query Reply Summary (QCODE 0x80)
	        // Lists the Query Reply types this terminal will supply.
	        // ---------------------------------------------------------------------
	        baos.write(new byte[] {
	            0x00, 0x18,                         // length
	            (byte) 0x81, (byte) 0x80,           // Query Reply + Summary
	            (byte) 0x81,                       // Usable Area
	            (byte) 0x84,                       // Character Sets
	            (byte) 0x85,                       // Color
	            (byte) 0x86,                       // Highlighting
	            (byte) 0x87,                       // Reply Modes
	            (byte) 0x88,                       // Field Outlining / OEM
	            (byte) 0x8C,                       // (additional)
	            (byte) 0x8F,                       // (additional)
	            (byte) 0x95,                       // DDM
	            (byte) 0x99,                       // (additional)
	            (byte) 0x9D,                       // (additional)
	            (byte) 0xA6,                       // Implicit Partition
	            (byte) 0xA8,                       // (additional)
	            (byte) 0xAB,                       // (additional)
	            (byte) 0xB0, (byte) 0xB1, (byte) 0xB2,
	            (byte) 0xB3, (byte) 0xB4, (byte) 0xB6
	        });

	        // ---------------------------------------------------------------------
	        // Usable Area (QCODE 0x81)
	        // ---------------------------------------------------------------------
	        baos.write(new byte[] {
	            0x00, 0x17,                         // length
	            (byte) 0x81, (byte) 0x81,           // Query Reply + Usable Area
	            0x01,                               // flags
	            0x00,
	            (byte) ((cols >> 8) & 0xFF), (byte) (cols & 0xFF),
	            (byte) ((rows >> 8) & 0xFF), (byte) (rows & 0xFF),
	            0x00, 0x00,
	            0x02, 0x00, (byte) 0x89,
	            0x00, 0x02, 0x00, (byte) 0x85,
	            0x09, 0x10, 0x0A, 0x00
	        });

	        // ---------------------------------------------------------------------
	        // Character Sets (QCODE 0x84)
	        // Advertise both the default set and the APL set (0xF1).
	        // Presence of set 0xF1 is what causes the host to send GE / SA CHARSET
	        // sequences for box-drawing characters instead of bare 0x85.
	        // ---------------------------------------------------------------------
	        baos.write(new byte[] {
	            0x00, 0x08,                         // length
	            (byte) 0x81, (byte) 0x84,           // Query Reply + Character Sets
	            0x00,                               // flags
	            0x0A, 0x00, 0x00                    // more flags / SDW
	        });

	        // ---------------------------------------------------------------------
	        // Color (QCODE 0x85)
	        // ---------------------------------------------------------------------
	        baos.write(new byte[] {
	            0x00, 0x1B,                         // length
	            (byte) 0x81, (byte) 0x85,           // Query Reply + Color
	            (byte) 0x82,                        // flags
	            0x00, 0x16, 0x19,
	            0x00, 0x00, 0x00, 0x00,
	            0x07, 0x00, 0x00, 0x00, 0x02, (byte) 0xB9,
	            0x00, 0x25, 0x01, 0x00,
	            (byte) 0xF1, 0x03, (byte) 0xC3, 0x01, 0x36
	        });

	        // ---------------------------------------------------------------------
	        // Highlighting (QCODE 0x86)
	        // ---------------------------------------------------------------------
	        baos.write(new byte[] {
	            0x00, 0x16,                         // length
	            (byte) 0x81, (byte) 0x86,           // Query Reply + Highlighting
	            0x00, 0x08, 0x00,
	            (byte) 0xF4, (byte) 0xF1, (byte) 0xF1,
	            (byte) 0xF2, (byte) 0xF2, (byte) 0xF3, (byte) 0xF3,
	            (byte) 0xF4, (byte) 0xF4, (byte) 0xF5, (byte) 0xF5,
	            (byte) 0xF6, (byte) 0xF6, (byte) 0xF7, (byte) 0xF7
	        });

	        // ---------------------------------------------------------------------
	        // Reply Modes (QCODE 0x87)
	        // ---------------------------------------------------------------------
	        baos.write(new byte[] {
	            0x00, 0x0D,                         // length
	            (byte) 0x81, (byte) 0x87,           // Query Reply + Reply Modes
	            0x04, 0x00,
	            (byte) 0xF0, (byte) 0xF1, (byte) 0xF1,
	            (byte) 0xF2, (byte) 0xF2, (byte) 0xF4, (byte) 0xF4
	        });

	        // ---------------------------------------------------------------------
	        // Field Outlining / OEM (QCODE 0x88)
	        // ---------------------------------------------------------------------
	        baos.write(new byte[] {
	            0x00, 0x07,
	            (byte) 0x81, (byte) 0x88,
	            0x00, 0x01, 0x02
	        });

	        // ---------------------------------------------------------------------
	        // Additional short replies (0x8C, etc.)
	        // ---------------------------------------------------------------------
	        baos.write(new byte[] {
	            0x00, 0x07,
	            (byte) 0x81, (byte) 0x8C,
	            0x00, 0x00, 0x00
	        });

	        // ---------------------------------------------------------------------
	        // DDM (QCODE 0x95)
	        // ---------------------------------------------------------------------
	        baos.write(new byte[] {
	            0x00, 0x0C,
	            (byte) 0x81, (byte) 0x95,
	            0x00, 0x00,
	            0x09, (byte) 0xC4,                 // LIMIN
	            0x09, (byte) 0xC4,                 // LIMOUT
	            0x01,                              // NSS
	            0x01                               // DDMSS
	        });

	        // ---------------------------------------------------------------------
	        // Additional replies (0x99, Implicit Partition 0xA6, etc.)
	        // Kept from the original implementation for compatibility.
	        // ---------------------------------------------------------------------
	        baos.write(new byte[] {
	            0x00, 0x06,
	            (byte) 0x81, (byte) 0x99,
	            0x00, 0x00
	        });

	        baos.write(new byte[] {
	            0x00, 0x11,
	            (byte) 0x81, (byte) 0xA6,
	            0x00, 0x00, 0x0B, 0x01, 0x00,
	            (byte) ((cols >> 8) & 0xFF), (byte) (cols & 0xFF),
	            0x00, 0x18,
	            (byte) ((cols >> 8) & 0xFF), (byte) (cols & 0xFF),
	            (byte) ((rows >> 8) & 0xFF), (byte) (rows & 0xFF)
	        });

	        // Device characteristics / name / remaining replies from original
	        baos.write(new byte[] {
	            0x00, 0x1A,
	            (byte) 0x81, (byte) 0x8F,
	            0x00, 0x00,
	            (byte) 0xA3, (byte) 0x95, (byte) 0xF3, (byte) 0xF2,
	            (byte) 0xF7, (byte) 0xF0, 0x40, 0x40,
	            (byte) 0xC3, (byte) 0x93, (byte) 0x81, (byte) 0xA4,
	            (byte) 0x84, (byte) 0x85, (byte) 0xC1, (byte) 0xC9,
	            0x04, 0x01, 0x00, (byte) 0xAE
	        });

	        baos.write(new byte[] {
	            0x00, 0x19,
	            (byte) 0x81, (byte) 0x9D,
	            0x00, 0x01, 0x0E, 0x00, 0x0E, 0x00, 0x0F, 0x00, (byte) 0xAE,
	            (byte) 0xC3, (byte) 0x93, (byte) 0x81, (byte) 0xA4,
	            (byte) 0x84, (byte) 0x85, 0x61, (byte) 0xC1, (byte) 0xC9,
	            0x40, 0x40, 0x40
	        });

	        baos.write(new byte[] {
	            0x00, 0x09,
	            (byte) 0x81, (byte) 0xA8,
	            0x02, 0x00, (byte) 0xF0, (byte) 0xFF, (byte) 0xFF
	        });

	        baos.write(new byte[] {
	            0x00, 0x11,
	            (byte) 0x81, (byte) 0xAB,
	            0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
	            0x02, 0x00, 0x00, 0x04, 0x01, 0x00, 0x01
	        });

	        sendStructuredFieldResponse(baos.toByteArray());
	    } catch (IOException e) {
	        // intentionally quiet
	    }
	}
	
	private void sendQueryResponseTerse() {
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			int r = screenModel.getAlternateRows();
			int c = screenModel.getAlternateCols();
			baos.write(new byte[] { 0x00, 0x18, (byte) 0x81, (byte) 0x80, (byte) 0x81, (byte) 0x84, (byte) 0x85,
					(byte) 0x86, (byte) 0x87, (byte) 0x88, (byte) 0x8C, (byte) 0x8F, (byte) 0x95, (byte) 0x99,
					(byte) 0x9D, (byte) 0xA6, (byte) 0xA8, (byte) 0xAB, (byte) 0xB0, (byte) 0xB1, (byte) 0xB2,
					(byte) 0xB3, (byte) 0xB4, (byte) 0xB6, 0x00, 0x17, (byte) 0x81, (byte) 0x81, 0x01, 0x00,
					(byte) ((c >> 8) & 0xFF), (byte) (c & 0xFF), (byte) ((r >> 8) & 0xFF), (byte) (r & 0xFF), 0x00,
					0x00, 0x02, 0x00, (byte) 0x89, 0x00, 0x02, 0x00, (byte) 0x85, 0x09, 0x10, 0x0A, 0x00, 0x00, 0x08,
					(byte) 0x81, (byte) 0x84, 0x01, (byte) 0xE0, 0x00, 0x04, 0x00, 0x1B, (byte) 0x81, (byte) 0x85,
					(byte) 0x82, 0x00, 0x09, 0x0C, 0x00, 0x00, 0x00, 0x00, 0x07, 0x00, 0x10, 0x00, 0x02, (byte) 0xB9,
					0x00, 0x25, 0x01, 0x00, (byte) 0xF1, 0x03, (byte) 0xC3, 0x01, 0x36, 0x00, 0x16, (byte) 0x81,
					(byte) 0x86, 0x00, 0x08, 0x00, (byte) 0xF4, (byte) 0xF1, (byte) 0xF1, (byte) 0xF2, (byte) 0xF2,
					(byte) 0xF3, (byte) 0xF3, (byte) 0xF4, (byte) 0xF4, (byte) 0xF5, (byte) 0xF5, (byte) 0xF6,
					(byte) 0xF6, (byte) 0xF7, (byte) 0xF7, 0x00, 0x0D, (byte) 0x81, (byte) 0x87, 0x04, 0x00,
					(byte) 0xF0, (byte) 0xF1, (byte) 0xF1, (byte) 0xF2, (byte) 0xF2, (byte) 0xF4, (byte) 0xF4, 0x00,
					0x07, (byte) 0x81, (byte) 0x88, 0x00, 0x01, 0x02, 0x00, 0x07, (byte) 0x81, (byte) 0x8C, 0x00, 0x00,
					0x00, 0x00, 0x0C,
					// DDM (Distributed Data Management) Query Reply
					// 0 1 word Length Length of structure
					// 2 1 byte X'81' Query reply ID
					// 3 1 byte X'95' Query reply type
					// 4–5 2 bytes FLAGS Reserved
					// 6–7 2 bytes LIMIN Maximum DDM bytes allowed in inbound transmission
					// 8–9 2 bytes LIMOUT Maximum DDM bytes allowed in outbound transmission
					// 10 1 byte NSS Number of subsets identifier
					// 11 1 byte DDMSS DDM subset identifier
					//
					(byte) 0x81, (byte) 0x95, 0x00, 0x00, 0x09, (byte) 0xC4, 0x09, (byte) 0xC4, 0x01, 0x01, 0x00, 0x06,
					(byte) 0x81, (byte) 0x99, 0x00, 0x00, 0x00, 0x11, (byte) 0x81, (byte) 0xA6, 0x00, 0x00, 0x0B, 0x01,
					0x00, (byte) ((c >> 8) & 0xFF), (byte) (c & 0xFF), 0x00, 0x18, (byte) ((c >> 8) & 0xFF),
					(byte) (c & 0xFF), (byte) ((r >> 8) & 0xFF), (byte) (r & 0xFF), 0x00, 0x1A, (byte) 0x81,
					(byte) 0x8F, 0x00, 0x00, (byte) 0xA3, (byte) 0x95, (byte) 0xF3, (byte) 0xF2, (byte) 0xF7,
					(byte) 0xF0, 0x40, 0x40, (byte) 0xC3, (byte) 0x93, (byte) 0x81, (byte) 0xA4, (byte) 0x84,
					(byte) 0x85, (byte) 0xC1, (byte) 0xC9, 0x04, 0x01, 0x00, (byte) 0xAE, 0x00, 0x19, (byte) 0x81,
					(byte) 0x9D, 0x00, 0x01, 0x0E, 0x00, 0x0E, 0x00, 0x0F, 0x00, (byte) 0xAE, (byte) 0xC3, (byte) 0x93,
					(byte) 0x81, (byte) 0xA4, (byte) 0x84, (byte) 0x85, 0x61, (byte) 0xC1, (byte) 0xC9, 0x40, 0x40,
					0x40, 0x00, 0x09, (byte) 0x81, (byte) 0xA8, 0x02, 0x00, (byte) 0xF0, (byte) 0xFF, (byte) 0xFF, 0x00,
					0x11, (byte) 0x81, (byte) 0xAB, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x02, 0x00, 0x00, 0x04, 0x01,
					0x00, 0x01 });
			sendStructuredFieldResponse(baos.toByteArray());
		} catch (IOException e) {
		}
	}

	private void sendStructuredFieldResponse(byte[] sfData) throws IOException {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		baos.write(AID_STRUCTURED_FIELD);
		baos.write(sfData);
		sendData(baos.toByteArray());
	}

	private void sendData(byte[] data) throws IOException {
		streamRecorder.recordOutbound(data, tn3270eMode, screenModel.getRows(), screenModel.getCols());
		ByteArrayOutputStream fullPacket = new ByteArrayOutputStream();
		if (tn3270eMode) {
			// We're in TN3270E mode - add 5-byte header
			//boolean isResponse = false;
            
            //if (isResponse && responses) {
			if (supportsResponses) {
                // ===== RESPONSE Format (for Query Response, BIND response, etc.) =====
                // Format: [0x02][Flags][Flags][Length MSB][Length LSB][Data][IAC EOR]
                fullPacket.write(0x02);  // DataType: RESPONSE
                fullPacket.write(0x00);  // Response flags byte 1
                fullPacket.write(0x00);  // Response flags byte 2
                
                // Length: actual data length
                int len = data.length;
                fullPacket.write((len >> 8) & 0xFF);  // Length MSB
                fullPacket.write(len & 0xFF);         // Length LSB

                logger.info("═══ Outbound TN3270E Packet (RESPONSE) ═══");
                logger.info(String.format("Header: [0x02][0x00][0x00][0x%02X][0x%02X]",
                                         (len >> 8) & 0xFF, len & 0xFF));
                logger.info("DataType: 0x02 (RESPONSE)");
                logger.info("Length: " + len + " bytes");
                logger.info("Total: " + (len + 7) + " bytes (header + data + IAC EOR)");

            } else {
            	fullPacket.write(TN3270E_DT_3270_DATA);
            	fullPacket.write(0);
            	fullPacket.write(0);
            	fullPacket.write(0);
				fullPacket.write(0);
            }
		}
		for (byte b : data) {
			fullPacket.write(b);
			if (b == (byte) 0xFF)
				fullPacket.write((byte) 0xFF);
		}
		fullPacket.write(IAC);
		fullPacket.write(EOR);
		output.write(fullPacket.toByteArray());
		output.flush();
	}
	
	private int decode3270Address(byte b1, byte b2) {
	    int first = b1 & 0xFF;
	    int second = b2 & 0xFF;
	    int address;

	    switch (first & 0xC0) {
	        case 0x00: // 14-bit binary
	            address = (first << 8) | second;
	            break;

	        case 0x40: // 12-bit coded
	        case 0xC0: // 12-bit coded
	            address = ((first & 0x3F) << 6)
	                    | (second & 0x3F);
	            break;

	        default: // 0x80 is reserved in 12/14-bit mode
	            return -1;
	    }

	    return address < screenModel.getSize() ? address : -1;
	}

	private int decode3270AddressOld(byte b1, byte b2) {
		int i = ((b1 & 0xFF) << 8) | (b2 & 0xFF);
		if ((b1 & 0xC0) != 0)
			i = ((b1 & 0x3F) << 6) | (b2 & 0x3F);
		return i % screenModel.getSize();
	}

	private byte[] encode3270Address(int a) {
		a &= 0x3FFF;
		if (a >= 0x1000)
			return new byte[] { (byte) (a >> 8), (byte) a };
		return new byte[] { ADDRESS_TABLE[(a >> 6) & 0x3F], ADDRESS_TABLE[a & 0x3F] };
	}

	private char fetchDisplayChar(byte[] data, int[] idxRef) {
		int i = idxRef[0];
		if (!safeConsume(data, i, 1))
			return ' ';
		byte b = data[i];
		if (b == ORDER_GE) {
			if (!safeConsume(data, i + 1, 1)) {
				idxRef[0] = i + 1;
				return ' ';
			}
			byte op = data[i + 1];
			idxRef[0] = i + 2;
			return EBCDIC_TO_APL[op & 0xFF];
		} else {
			idxRef[0] = i + 1;
			return decodeBufferCharacter(b & 0xFF, false);
		}
	}

	private boolean safeConsume(byte[] d, int i, int n) {
		return i + n <= d.length;
	}

	public void showFileTransferDialog(boolean isDownload) {
		if (!connected) {
			JOptionPane.showMessageDialog(getParentFrame(), "Not connected to host.", "Connection Required",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		JDialog dialog = new JDialog(getParentFrame(), isDownload ? "Download from Host" : "Upload to Host", true);
		dialog.setLayout(new BorderLayout());

		JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton transferBtn = new JButton(isDownload ? "Download" : "Upload");
		JButton cancelBtn = new JButton("Cancel");
		btnPanel.add(cancelBtn);
		btnPanel.add(transferBtn);

		JPanel mainPanel = new JPanel(new GridBagLayout());
		mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.anchor = GridBagConstraints.WEST;

		gbc.gridx = 0;
		gbc.gridy = 0;
		mainPanel.add(new JLabel("Host System:"), gbc);
		gbc.gridx = 1;
		gbc.gridwidth = 2;
		JComboBox<String> hostTypeBox = new JComboBox<>(new String[] { "TSO (z/OS)", "CMS (z/VM)" });
		hostTypeBox.setSelectedIndex(hostType == HostType.TSO ? 0 : 1);
		mainPanel.add(hostTypeBox, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.gridwidth = 3;
		JCheckBox useClipboardCheck = new JCheckBox("Transfer to/from Clipboard (Text Only)");
		mainPanel.add(useClipboardCheck, gbc);

		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.gridwidth = 1;
		JLabel fileLabel = new JLabel("Local File:");
		mainPanel.add(fileLabel, gbc);
		gbc.gridx = 1;
		JTextField localFileField = new JTextField(30);
		mainPanel.add(localFileField, gbc);
		gbc.gridx = 2;
		JButton browseBtn = new JButton("Browse...");
		mainPanel.add(browseBtn, gbc);

		gbc.gridx = 0;
		gbc.gridy = 3;
		JLabel datasetLabel = new JLabel("Host Dataset:");
		mainPanel.add(datasetLabel, gbc);
		gbc.gridx = 1;
		gbc.gridwidth = 2;
		JTextField hostDatasetField = new JTextField(30);
		hostDatasetField.setText(hostType == HostType.TSO ? "USER.TEST.DATA" : "TEST DATA A");
		mainPanel.add(hostDatasetField, gbc);

		gbc.gridx = 0;
		gbc.gridy = 4;
		gbc.gridwidth = 1;
		mainPanel.add(new JLabel("Transfer Mode:"), gbc);
		gbc.gridx = 1;
		gbc.gridwidth = 2;
		JComboBox<String> modeBox = new JComboBox<>(new String[] { "ASCII (Text)", "BINARY" });
		mainPanel.add(modeBox, gbc);

		gbc.gridx = 0;
		gbc.gridy = 5;
		gbc.gridwidth = 3;
		JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		JCheckBox crlfCheck = new JCheckBox("CRLF (Text Mode)", true);
		JCheckBox appendCheck = new JCheckBox("Append", false);
		optionsPanel.add(crlfCheck);
		optionsPanel.add(Box.createHorizontalStrut(15));
		optionsPanel.add(appendCheck);
		mainPanel.add(optionsPanel, gbc);

		gbc.gridy = 6;
		JPanel allocPanel = new JPanel(new GridBagLayout());
		allocPanel.setBorder(BorderFactory.createTitledBorder("Host Allocation / Format Parameters"));
		GridBagConstraints agbc = new GridBagConstraints();
		agbc.insets = new Insets(2, 5, 2, 5);
		agbc.fill = GridBagConstraints.HORIZONTAL;

		agbc.gridx = 0;
		agbc.gridy = 0;
		allocPanel.add(new JLabel("RECFM:"), agbc);
		agbc.gridx = 1;
		JComboBox<String> recfmBox = new JComboBox<>(new String[] { "V", "F", "U", "" });
		allocPanel.add(recfmBox, agbc);
		agbc.gridx = 2;
		allocPanel.add(new JLabel("LRECL:"), agbc);
		agbc.gridx = 3;
		JTextField lreclField = new JTextField("", 5);
		allocPanel.add(lreclField, agbc);

		agbc.gridx = 0;
		agbc.gridy = 1;
		allocPanel.add(new JLabel("BLKSIZE:"), agbc);
		agbc.gridx = 1;
		JTextField blksizeField = new JTextField("", 6);
		allocPanel.add(blksizeField, agbc);
		agbc.gridx = 2;
		JLabel spaceLabel = new JLabel("SPACE:");
		allocPanel.add(spaceLabel, agbc);
		agbc.gridx = 3;
		JTextField spaceField = new JTextField("", 8);
		allocPanel.add(spaceField, agbc);

		mainPanel.add(allocPanel, gbc);

		// LISTENERS
		useClipboardCheck.addActionListener(e -> {
			boolean useClip = useClipboardCheck.isSelected();
			localFileField.setEnabled(!useClip);
			browseBtn.setEnabled(!useClip);
			fileLabel.setText(useClip ? "Source/Dest:" : "Local File:");
			localFileField.setText(useClip ? "(System Clipboard)" : "");

			modeBox.setEnabled(!useClip);
			if (useClip) {
				modeBox.setSelectedIndex(0);
				crlfCheck.setSelected(true);
				crlfCheck.setEnabled(false);
			} else {
				crlfCheck.setEnabled(modeBox.getSelectedIndex() == 0);
			}
			recfmBox.setEnabled(!useClip);
			lreclField.setEnabled(!useClip);
			blksizeField.setEnabled(!useClip);
			spaceField.setEnabled(!useClip);
		});

		hostTypeBox.addActionListener(e -> {
			boolean tso = (hostTypeBox.getSelectedIndex() == 0);
			datasetLabel.setText(tso ? "Host Dataset:" : "Host File:");
			spaceLabel.setVisible(tso);
			spaceField.setVisible(tso);

			if (!useClipboardCheck.isSelected() && !localFileField.getText().isEmpty()) {
				String path = localFileField.getText();
				String name = new File(path).getName().toUpperCase();
				if (tso)
					hostDatasetField.setText(name);
				else
					hostDatasetField.setText(name.replace('.', ' ') + " A");
			}
		});

		browseBtn.addActionListener(e -> {
			JFileChooser fc = new JFileChooser();
			if (isDownload ? fc.showSaveDialog(dialog) == JFileChooser.APPROVE_OPTION
					: fc.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
				File f = fc.getSelectedFile();
				localFileField.setText(f.getAbsolutePath());

				String name = f.getName().toUpperCase();
				boolean isTSO = (hostTypeBox.getSelectedIndex() == 0);
				if (isTSO)
					hostDatasetField.setText(name);
				else {
					String cmsName = name.replace('.', ' ');
					if (!cmsName.endsWith(" A"))
						cmsName += " A";
					hostDatasetField.setText(cmsName);
				}
			}
		});

		modeBox.addActionListener(e -> {
			boolean isAscii = (modeBox.getSelectedIndex() == 0);
			crlfCheck.setEnabled(isAscii);
			crlfCheck.setSelected(isAscii);
		});

		// --- TRANSFER ACTION ---
		transferBtn.addActionListener(e -> {
			boolean ascii = (modeBox.getSelectedIndex() == 0);
			boolean isClipboard = useClipboardCheck.isSelected();

			HostType selectedHostType = hostTypeBox.getSelectedIndex() == 0 ? HostType.TSO : HostType.CMS;
			String dataset = hostDatasetField.getText().trim();

			if (dataset.isEmpty()) {
				JOptionPane.showMessageDialog(dialog, "Please specify a Host Dataset/File.", "Error",
						JOptionPane.ERROR_MESSAGE);
				return;
			}

			// --- AUTO-DETECT LINUX ---
			// Priority: 1. Inferred type (if Linux) 2. Dropdown Selection
			HostType inferredType = inferHostType(dataset);
			HostType actualHostType = (inferredType == HostType.LINUX) ? HostType.LINUX : selectedHostType;

			// ============================
			// 1. CLIPBOARD TRANSFER
			// ============================
			if (isClipboard) {
				dialog.dispose();

				if (isDownload) {
					// DOWNLOAD HOST -> CLIPBOARD
					// Routes to Linux or Mainframe logic based on actualHostType
					downloadTextFromHost(dataset, actualHostType, new MemoryTransferCallback() {
						// UPDATED: Now receives byte[] to support binary safety
						public void onDownloadComplete(byte[] content) {
							// Safety check for binary garbage on clipboard
							if (AIManager.isLikelyBinary(content)) {
								int confirm = JOptionPane.showConfirmDialog(getParentFrame(),
										"The file '" + dataset + "' appears to be binary.\n"
												+ "Placing this data on the Clipboard may result in garbage text.\n\n"
												+ "Proceed anyway?",
										"Binary Detection Warning", JOptionPane.YES_NO_OPTION,
										JOptionPane.WARNING_MESSAGE);
								if (confirm != JOptionPane.YES_OPTION)
									return;
							}
							try {
								// Convert to String for Clipboard (UTF-8 assumption safe for text)
								String text = new String(content, StandardCharsets.UTF_8);
								Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text),
										null);
								JOptionPane.showMessageDialog(getParentFrame(),
										"Downloaded " + content.length + " bytes to Clipboard.\nFrom: " + dataset);
							} catch (Exception ex) {
								onError("Clipboard access failed: " + ex.getMessage());
							}
						}

						public void onUploadComplete() {
						}

						public void onError(String msg) {
							JOptionPane.showMessageDialog(getParentFrame(), "Download Failed: " + msg, "Error",
									JOptionPane.ERROR_MESSAGE);
						}
					});
				} else {
					// UPLOAD CLIPBOARD -> HOST
					try {
						String text = (String) Toolkit.getDefaultToolkit().getSystemClipboard()
								.getData(DataFlavor.stringFlavor);
						if (text == null)
							text = "";

						uploadTextToHost(text, dataset, actualHostType, new MemoryTransferCallback() {
							public void onUploadComplete() {
								JOptionPane.showMessageDialog(getParentFrame(),
										"Successfully uploaded Clipboard content to " + dataset);
							}

							public void onDownloadComplete(byte[] c) {
							}

							public void onError(String msg) {
								JOptionPane.showMessageDialog(getParentFrame(), "Upload Failed: " + msg, "Error",
										JOptionPane.ERROR_MESSAGE);
							}
						});
					} catch (Exception ex) {
						JOptionPane.showMessageDialog(dialog, "Could not read text from Clipboard.", "Error",
								JOptionPane.ERROR_MESSAGE);
					}
				}
				return;
			}

			// ============================
			// 2. FILE TRANSFER
			// ============================
			String localPath = localFileField.getText().trim();
			if (localPath.isEmpty()) {
				JOptionPane.showMessageDialog(dialog, "Please specify a Local File.", "Error",
						JOptionPane.ERROR_MESSAGE);
				return;
			}
			File localFile = new File(localPath);

			if (actualHostType == HostType.LINUX) {
				// --- LINUX FILE HANDLING (New Branch) ---
				dialog.dispose();
				if (isDownload) {
					downloadTextFromLinuxConsole(dataset, new MemoryTransferCallback() {
						public void onDownloadComplete(byte[] content) {
							try {
								// Write RAW BYTES (Preserves binary fidelity)
								java.nio.file.Files.write(localFile.toPath(), content);
								JOptionPane.showMessageDialog(getParentFrame(), "Downloaded to " + localFile.getName());
							} catch (IOException ex) {
								onError("File write error: " + ex.getMessage());
							}
						}

						public void onUploadComplete() {
						}

						public void onError(String msg) {
							JOptionPane.showMessageDialog(getParentFrame(), "Download Failed: " + msg, "Error",
									JOptionPane.ERROR_MESSAGE);
						}
					});
				} else {
					// Upload
					if (!localFile.exists()) {
						JOptionPane.showMessageDialog(getParentFrame(), "Local file not found.", "Error",
								JOptionPane.ERROR_MESSAGE);
						return;
					}
					try {
						byte[] data = java.nio.file.Files.readAllBytes(localFile.toPath());
						uploadTextToLinuxConsole(data, dataset, new MemoryTransferCallback() {
							public void onUploadComplete() {
								JOptionPane.showMessageDialog(getParentFrame(), "Upload Complete.");
							}

							public void onDownloadComplete(byte[] c) {
							}

							public void onError(String msg) {
								JOptionPane.showMessageDialog(getParentFrame(), "Upload Failed: " + msg, "Error",
										JOptionPane.ERROR_MESSAGE);
							}
						});
					} catch (IOException ex) {
						JOptionPane.showMessageDialog(getParentFrame(), "Read error: " + ex.getMessage(), "Error",
								JOptionPane.ERROR_MESSAGE);
					}
				}
				return;
			}

			// --- MAINFRAME IND$FILE HANDLING (Existing) ---
			String lrecl = lreclField.getText().trim();
			if (!isDownload && lrecl.isEmpty() && ascii)
				lrecl = "255";

			this.hostType = actualHostType; // Use the verified host type

			String cmd = buildIndFileCommand(isDownload, hostType == HostType.TSO, dataset, ascii,
					crlfCheck.isSelected(), appendCheck.isSelected(), (String) recfmBox.getSelectedItem(), lrecl,
					blksizeField.getText().trim(), spaceField.getText().trim());

			dialog.dispose();
			initiateFileTransfer(localPath, cmd, isDownload);
		});

		cancelBtn.addActionListener(e -> dialog.dispose());

		dialog.add(mainPanel, BorderLayout.CENTER);
		dialog.add(btnPanel, BorderLayout.SOUTH);

		boolean startTso = (hostTypeBox.getSelectedIndex() == 0);
		spaceLabel.setVisible(startTso);
		spaceField.setVisible(startTso);

		dialog.pack();
		dialog.setLocationRelativeTo(getParentFrame());
		dialog.setVisible(true);
	}

	private void handleDataChain(byte[] data, int offset, int length) {
		if (offset + 3 >= data.length)
			return;
		byte op = data[offset + 3];
		switch (op) {
		case DC_OPEN:
			handleDCOpen(data, offset, length);
			break;
		case DC_CLOSE:
			handleDCClose(data, offset, length);
			break;
		case DC_SET_CURSOR:
			handleDCSetCursor(data, offset, length);
			break;
		case DC_GET:
			handleDCGet(data, offset, length);
			break;
		case DC_INSERT:
			handleDCInsert(data, offset, length);
			break;
		}
	}

	public void initiateFileTransfer(String localFilePath, String command, boolean isDownload) {
		try {
			currentFile = new File(localFilePath);
			ftDirection = isDownload ? FileTransferDirection.DOWNLOAD : FileTransferDirection.UPLOAD;
			ftIsText = command.toUpperCase().contains("ASCII") || command.toUpperCase().contains("CRLF");
			ftIsMessage = false;
			ftHadSuccessfulTransfer = false;
			transferredBytes = 0;
			// showProgressDialog(isDownload ? "Downloading..." : "Uploading...");
			// updateProgressDialog("Sending command...", "Bytes: 0");
			// FIX: Show dialog immediately with indeterminate state until Host responds
			// with Open
			showProgressDialog(isDownload ? "Downloading..." : "Uploading...", 0);
			updateProgressDialog("Sending command...", "Bytes: 0", 0);
			int homePos = -1, size = screenModel.getSize();
			for (int i = 0; i < size; i++) {
				if (screenModel.isFieldStart(i) && (screenModel.getAttr(i) & 0x20) == 0) {
					homePos = i + 1;
					break;
				}
			}
			if (homePos != -1)
				screenModel.setCursorPos(homePos % size);
			else
				tabToNextField();
			eraseToEndOfField();
			int cPos = screenModel.getCursorPos();
			for (char c : command.toCharArray()) {
				if (!screenModel.isProtected(cPos)) {
					screenModel.setChar(cPos, c);
					screenModel.setModified(cPos);
					cPos = (cPos + 1) % size;
					screenModel.setCursorPos(cPos);
				}
			}
			terminalPanel.repaint();
			sendAID(AID_ENTER);
		} catch (Exception e) {
			statusBar.setStatus("Transfer Error: " + e.getMessage());
			closeProgressDialog();
		}
	}

	public String buildIndFileCommand(boolean isDownload, boolean isTSO, String hostDataset, boolean isAscii,
			boolean useCrlf, boolean append, String recfm, String lrecl, String blksize, String space) {
		StringBuilder cmd = new StringBuilder();
		cmd.append("IND$FILE ");
		cmd.append(isDownload ? "GET " : "PUT ");
		cmd.append(hostDataset);
		if (!isTSO) {
			StringBuilder params = new StringBuilder();
			if (isAscii)
				params.append(" ASCII");
			if (useCrlf && isAscii)
				params.append(" CRLF");
			if (append)
				params.append(" APPEND");
			if (!isDownload && !recfm.isEmpty()) {
				params.append(" RECFM ").append(recfm);
				if (!lrecl.isEmpty())
					params.append(" LRECL ").append(lrecl);
			}
			if (params.length() > 0)
				cmd.append(" (").append(params.toString().trim()).append(")");
		} else {
			if (isAscii)
				cmd.append(" ASCII");
			if (useCrlf && isAscii)
				cmd.append(" CRLF");
			if (append)
				cmd.append(" APPEND");
			if (!isDownload) {
				if (!recfm.isEmpty())
					cmd.append(" RECFM(").append(recfm).append(")");
				if (!lrecl.isEmpty())
					cmd.append(" LRECL(").append(lrecl).append(")");
				if (!blksize.isEmpty())
					cmd.append(" BLKSIZE(").append(blksize).append(")");
				if (!space.isEmpty())
					cmd.append(" SPACE(").append(space).append(")");
			} else {
				if (isAscii && !recfm.isEmpty())
					cmd.append(" RECFM(").append(recfm).append(")");
			}
		}
		return cmd.toString();
	}

	private void handleDCOpen(byte[] data, int offset, int length) {
		String filename = "";
		// Parse the filename from the SF header (usually FT:DATA or FT:MSG)
		for (int i = offset; i < offset + length - 3; i++) {
			if (data[i] == 0x46 && data[i + 1] == 0x54 && data[i + 2] == 0x3A) { // "FT:"
				StringBuilder sb = new StringBuilder();
				for (int j = i; j < offset + length; j++) {
					byte b = data[j];
					if (b == 0x00 || b == (byte) 0xFF)
						break;
					sb.append((char) (b & 0xFF));
				}
				filename = sb.toString().trim();
				break;
			}
		}

		// If the filename we parsed isn't empty, update our state
		if (!filename.isEmpty()) {
			// If we are initiating a memory transfer, we might want to keep the requested
			// name
			// but usually the Host sends 'FT:DATA' for the actual data phase.
			// Only update if it's not generic 'FT:DATA' or if we aren't in memory mode?
			// Actually, just updating it is fine for logging.
			if (!isMemoryTransfer) {
				currentFilename = filename;
			}
		}

		// Handle Messages (FT:MSG) - e.g. completion or error messages
		if (filename != null && filename.contains("FT:MSG")) {
			ftIsMessage = true;
			blockSequence = 0;
			sendDCOpenResponse(true, 0);
			return;
		}

		ftIsMessage = false;

		// Determine Direction: 0x01 at offset+14 means Host GETs (Upload), otherwise
		// Host PUTs (Download)
		boolean hostWillGet = (offset + 14 < data.length) && (data[offset + 14] == 0x01);

		try {
			// --- FIX: Logic check for File vs Memory ---
			// Only complain about missing currentFile if we are NOT doing a memory transfer
			if (!isMemoryTransfer && currentFile == null) {
				closeProgressDialog();
				showMessageDialog("No file specified", "Transfer Error", true);
				sendDCOpenResponse(false, 0x1B00);
				return;
			}

			if (hostWillGet) {
				// --- UPLOAD (Host Reads) ---
				if (isMemoryTransfer) {
					// Memory Upload
					if (memoryUploadData == null) {
						sendDCOpenResponse(false, 0x1B00);
						return;
					}
					uploadStream = new ByteArrayInputStream(memoryUploadData);
					pendingCR = false;
					transferredBytes = 0;
					showProgressDialog("Uploading to Host...", memoryUploadData.length);
					updateProgressDialog("Sending data...", "Bytes: 0", 0);
				} else {
					// File Upload
					if (!currentFile.exists()) {
						closeProgressDialog();
						showMessageDialog("File not found", "Error", true);
						sendDCOpenResponse(false, 0x1B00);
						return;
					}
					uploadStream = new FileInputStream(currentFile);
					pendingCR = false;
					transferredBytes = 0;
					long totalSize = currentFile.length();
					showProgressDialog("Uploading...", (int) totalSize);
					updateProgressDialog("Sending data...", "Bytes: 0", 0);
				}
			} else {
				// --- DOWNLOAD (Host Writes) ---
				if (isMemoryTransfer) {
					// Memory Download
					memoryDownloadBuffer = new ByteArrayOutputStream();
					downloadStream = memoryDownloadBuffer; // Polymorphism at work
					transferredBytes = 0;
					showProgressDialog("Downloading from Host...", 0);
					updateProgressDialog("Receiving data...", "Bytes: 0", 0);
				} else {
					// File Download
					downloadStream = new FileOutputStream(currentFile);
					transferredBytes = 0;
					showProgressDialog("Downloading...", 0);
					updateProgressDialog("Receiving data...", "Bytes: 0", 0);
				}
			}

			ftState = FileTransferState.TRANSFER_IN_PROGRESS;
			blockSequence = 0;
			sendDCOpenResponse(true, 0);

		} catch (IOException e) {
			closeProgressDialog();
			showMessageDialog("File error: " + e.getMessage(), "Error", true);
			sendDCOpenResponse(false, 0x2000);
		}
	}

	private void handleDCOpenOld(byte[] data, int offset, int length) {
		String filename = "";
		for (int i = offset; i < offset + length - 3; i++) {
			if (data[i] == 0x46 && data[i + 1] == 0x54 && data[i + 2] == 0x3A) {
				StringBuilder sb = new StringBuilder();
				for (int j = i; j < offset + length; j++) {
					byte b = data[j];
					if (b == 0x00 || b == (byte) 0xFF)
						break;
					sb.append((char) (b & 0xFF));
				}
				filename = sb.toString().trim();
				break;
			}
		}
		currentFilename = filename;
		if (filename != null && filename.contains("FT:MSG")) {
			ftIsMessage = true;
			blockSequence = 0;
			sendDCOpenResponse(true, 0);
			return;
		}
		ftIsMessage = false;
		boolean hostWillGet = (offset + 14 < data.length) && (data[offset + 14] == 0x01);
		try {
			if (currentFile == null) {
				closeProgressDialog();
				showMessageDialog("No file specified", "Transfer Error", true);
				sendDCOpenResponse(false, 0x1B00);
				return;
			}
			if (hostWillGet) {
				// HOST WANTS TO READ (UPLOAD)
				if (isMemoryTransfer) {
					if (memoryUploadData == null) {
						sendDCOpenResponse(false, 0x1B00);
						return;
					}
					// Wrap byte array in stream
					uploadStream = new ByteArrayInputStream(memoryUploadData);
					transferredBytes = 0;
					showProgressDialog("Uploading to Host...", memoryUploadData.length);
				} else {
					if (!currentFile.exists()) {
						closeProgressDialog();
						showMessageDialog("File not found", "Error", true);
						sendDCOpenResponse(false, 0x1B00);
						return;
					}
					uploadStream = new FileInputStream(currentFile);
					pendingCR = false;
					transferredBytes = 0;
					// updateProgressDialog("Sending data...", "Bytes: 0");
					long totalSize = currentFile.length();

					// FIX: Initialize with Max Size
					showProgressDialog("Uploading...", (int) totalSize);
					updateProgressDialog("Sending data...", "Bytes: 0", 0);
				}
			} else {
				// HOST WANTS TO WRITE (DOWNLOAD)
				if (isMemoryTransfer) {
					memoryDownloadBuffer = new ByteArrayOutputStream();
					downloadStream = memoryDownloadBuffer; // Polymorphism! ByteArrayOutputStream is an OutputStream
					transferredBytes = 0;
					showProgressDialog("Downloading from Host...", 0);
				} else {
					downloadStream = new FileOutputStream(currentFile);
					transferredBytes = 0;
					// updateProgressDialog("Receiving data...", "Bytes: 0");
					// FIX: Initialize indeterminate
					showProgressDialog("Downloading...", 0);
					updateProgressDialog("Receiving data...", "Bytes: 0", 0);
				}
			}
			ftState = FileTransferState.TRANSFER_IN_PROGRESS;
			blockSequence = 0;
			sendDCOpenResponse(true, 0);
		} catch (IOException e) {
			closeProgressDialog();
			showMessageDialog("File error: " + e.getMessage(), "Error", true);
			sendDCOpenResponse(false, 0x2000);
		}
	}

	private void handleDCClose(byte[] data, int offset, int length) {
		try {
			if (downloadStream != null) {
				downloadStream.flush();
				downloadStream.close();
				downloadStream = null;
			}
			if (uploadStream != null) {
				uploadStream.close();
				uploadStream = null;
			}
		} catch (IOException e) {
			closeProgressDialog();
			sendDCCloseResponse(false, 0x7100);
			return;
		}
		ftIsMessage = false;
		ftHadSuccessfulTransfer = false;
		blockSequence = 0;
		sendDCCloseResponse(true, 0);
	}

	private void handleDCSetCursor(byte[] data, int offset, int length) {
		int payloadOffset = offset + 4;
		if (payloadOffset < data.length && data[payloadOffset] == ORDER_SBA) {
			if (payloadOffset + 2 < data.length) {
				int newPos = decode3270Address(data[payloadOffset + 1], data[payloadOffset + 2]);
				if (newPos >= 0 && newPos < screenModel.getSize()) {
					screenModel.setCursorPos(newPos);
					terminalPanel.repaint();
					updateStatusBar();
				}
			}
		}
	}

	private void handleDCGet(byte[] data, int offset, int length) {
		if (uploadStream == null) {
			sendDCGetResponse(false, 0x2200, null, 0);
			return;
		}
		try {
			ByteArrayOutputStream blockBuffer = new ByteArrayOutputStream(2048);
			int ch;
			boolean eof = false;
			if (ftIsText) {
				while (blockBuffer.size() < 1900) {
					ch = uploadStream.read();
					if (ch == -1) {
						eof = true;
						break;
					}
					if (ch == '\n') {
						blockBuffer.write(0x0D);
						blockBuffer.write(0x0A);
					} else if (ch == '\r') {
						continue;
					} else
						blockBuffer.write(ch);
					if (blockBuffer.size() > 2000)
						break;
				}
			} else {
				byte[] chunk = new byte[2000];
				int count = uploadStream.read(chunk);
				if (count > 0)
					blockBuffer.write(chunk, 0, count);
				else
					eof = true;
			}
			byte[] dataToSend = blockBuffer.toByteArray();
			if (dataToSend.length > 0) {
				blockSequence++;
				transferredBytes += dataToSend.length;
				sendDCGetResponse(true, 0, dataToSend, dataToSend.length);
				// updateProgressDialog("Uploading block " + blockSequence, "Bytes: " +
				// transferredBytes);
				// FIX: Update with Value
				updateProgressDialog("Uploading block " + blockSequence, "Bytes: " + transferredBytes,
						(int) transferredBytes);
			} else if (eof) {
				uploadStream.close();
				uploadStream = null;
				sendDCGetResponse(false, 0x2200, null, 0);
			}
		} catch (IOException e) {
			sendDCGetResponse(false, 0x2000, null, 0);
			closeProgressDialog();
			showMessageDialog("Upload error", "Error", true);
		}
	}

	private void handleDCInsert(byte[] data, int offset, int length) {
		if (ftIsMessage) {
			if (blockSequence > 0) {
				blockSequence++;
				sendDCInsertResponse(true, 0);
				return;
			}
			int markerOffset = offset + 7;
			if (markerOffset + 2 >= data.length || data[markerOffset] != 0x61)
				return;
			int dataLen = (((data[markerOffset + 1] & 0xFF) << 8) | (data[markerOffset + 2] & 0xFF)) - 5;
			if (dataLen > 0 && markerOffset + 3 + dataLen <= data.length) {
				String message = new String(data, markerOffset + 3, dataLen);
				// Fix: Aggressively remove '$' from anywhere in the completion message
				message = message.replace('$', ' ').trim();
				blockSequence++;
				sendDCInsertResponse(true, 0);
				try {
					if (downloadStream != null)
						downloadStream.close();
					if (uploadStream != null)
						uploadStream.close();
				} catch (Exception e) {
				}
				closeProgressDialog();
				boolean isError = message.contains("Error") || message.contains("TRANS13");

				// --- FIX: Bypass Dialog for Memory Transfers ---
				if (isMemoryTransfer) {
					if (transferCallback != null) {
						if (isError) {
							transferCallback.onError(message);
						} else {
							if (ftDirection == FileTransferDirection.DOWNLOAD) {
								/*
								 * String res = ""; if (memoryDownloadBuffer != null) { res = new
								 * String(memoryDownloadBuffer.toByteArray(), StandardCharsets.UTF_8); } //
								 * transferCallback.onDownloadComplete(res); // UPDATED: Return raw bytes
								 * directly. // Fixes binary file corruption for Mainframe transfers too.
								 * transferCallback.onDownloadComplete(memoryDownloadBuffer.toByteArray());
								 */
								byte[] xdata = (memoryDownloadBuffer != null) ? memoryDownloadBuffer.toByteArray()
										: new byte[0];
								transferCallback.onDownloadComplete(xdata);
							} else {
								transferCallback.onUploadComplete();
							}
						}
					}
					// Reset State
					isMemoryTransfer = false;
					memoryUploadData = null;
					memoryDownloadBuffer = null;
					transferCallback = null;
					ftState = FileTransferState.IDLE;
					return; // <--- RETURN HERE to skip showMessageDialog
				}
				// -----------------------------------------------

				showMessageDialog(message, isError ? "Transfer Error" : "Transfer Status", isError);
				ftState = FileTransferState.IDLE;
			}
			return;
		}

		// --- DATA BLOCK HANDLING (Bottom Half) ---
		if (downloadStream == null) {
			sendDCInsertResponse(false, 0x4700);
			return;
		}
		int markerOffset = offset + 7;
		if (markerOffset >= offset + length || data[markerOffset] != 0x61)
			return;
		try {
			int dataLen = (((data[markerOffset + 1] & 0xFF) << 8) | (data[markerOffset + 2] & 0xFF)) - 5;
			if (dataLen > 0) {
				byte[] fileData = new byte[dataLen];
				System.arraycopy(data, markerOffset + 3, fileData, 0, dataLen);
				if (ftIsText) {
					ByteArrayOutputStream clean = new ByteArrayOutputStream();
					for (int i = 0; i < dataLen; i++) {
						byte b = fileData[i];
						if (b == 0x0D)
							continue;
						if (b == 0x0A)
							clean.write('\n');
						else if (b != 0x1A)
							clean.write(b);
					}
					downloadStream.write(clean.toByteArray());
				} else
					downloadStream.write(fileData);
				transferredBytes += dataLen;
				blockSequence++;
				sendDCInsertResponse(true, 0);

				// Optional: Only update progress bar if we have a dialog open
				if (progressDialog != null && progressDialog.isVisible()) {
					updateProgressDialog("Downloading block " + blockSequence, "Bytes: " + transferredBytes,
							(int) transferredBytes);
				}
			} else
				sendDCInsertResponse(true, 0);
		} catch (IOException e) {
			closeProgressDialog();
			sendDCInsertResponse(false, 0x4700);
		}
	}

	/*
	 * private void handleDCInsertOld(byte[] data, int offset, int length) { if
	 * (ftIsMessage) { if (blockSequence > 0) { blockSequence++;
	 * sendDCInsertResponse(true, 0); return; } int markerOffset = offset + 7; if
	 * (markerOffset + 2 >= data.length || data[markerOffset] != 0x61) return; int
	 * dataLen = (((data[markerOffset + 1] & 0xFF) << 8) | (data[markerOffset + 2] &
	 * 0xFF)) - 5; if (dataLen > 0 && markerOffset + 3 + dataLen <= data.length) {
	 * String message = new String(data, markerOffset + 3, dataLen); // if
	 * (message.endsWith("$")) // message = message.substring(0, message.length() -
	 * 1); // FIX: Aggressively remove '$' from anywhere in the completion message
	 * message = message.replace('$', ' ').trim(); blockSequence++;
	 * sendDCInsertResponse(true, 0); try { if (downloadStream != null)
	 * downloadStream.close(); if (uploadStream != null) uploadStream.close(); }
	 * catch (Exception e) { } // // NEW: Handle Memory Completion if
	 * (isMemoryTransfer && transferCallback != null) { if
	 * (message.contains("Error") || message.contains("TRANS13")) {
	 * transferCallback.onError(message); } else { if (ftDirection ==
	 * FileTransferDirection.DOWNLOAD) { // Convert the buffer to String String
	 * result = new String(memoryDownloadBuffer.toByteArray(),
	 * StandardCharsets.UTF_8); // Windows/Mainframe newline cleanup if needed
	 * transferCallback.onDownloadComplete(result); } else {
	 * transferCallback.onUploadComplete(); } } // Reset flag isMemoryTransfer =
	 * false; memoryUploadData = null; memoryDownloadBuffer = null; transferCallback
	 * = null; } // closeProgressDialog(); boolean isError =
	 * message.contains("Error") || message.contains("TRANS13");
	 * showMessageDialog(message, isError ? "Transfer Error" : "Transfer Status",
	 * isError); ftState = FileTransferState.IDLE; } return; } if (downloadStream ==
	 * null) { sendDCInsertResponse(false, 0x4700); return; } int markerOffset =
	 * offset + 7; if (markerOffset >= offset + length || data[markerOffset] !=
	 * 0x61) return; try { int dataLen = (((data[markerOffset + 1] & 0xFF) << 8) |
	 * (data[markerOffset + 2] & 0xFF)) - 5; if (dataLen > 0) { byte[] fileData =
	 * new byte[dataLen]; System.arraycopy(data, markerOffset + 3, fileData, 0,
	 * dataLen); if (ftIsText) { ByteArrayOutputStream clean = new
	 * ByteArrayOutputStream(); for (int i = 0; i < dataLen; i++) { byte b =
	 * fileData[i]; if (b == 0x0D) continue; if (b == 0x0A) clean.write('\n'); else
	 * if (b != 0x1A) clean.write(b); } downloadStream.write(clean.toByteArray()); }
	 * else downloadStream.write(fileData); transferredBytes += dataLen;
	 * blockSequence++; sendDCInsertResponse(true, 0); //
	 * updateProgressDialog("Downloading block " + blockSequence, "Bytes: " + //
	 * transferredBytes); // FIX: Pass 0 or current bytes to update (determinate bar
	 * won't move if // indeterminate, which is fine)
	 * updateProgressDialog("Downloading block " + blockSequence, "Bytes: " +
	 * transferredBytes, (int) transferredBytes); } else sendDCInsertResponse(true,
	 * 0); } catch (IOException e) { closeProgressDialog();
	 * sendDCInsertResponse(false, 0x4700); } }
	 */
	private void sendDCOpenResponse(boolean success, int errorCode) {
		sendResp((byte) DC_OPEN, success, errorCode);
	}

	private void sendDCCloseResponse(boolean success, int errorCode) {
		sendResp((byte) DC_CLOSE, success, errorCode);
	}

	private void sendDCInsertResponse(boolean success, int errorCode) {
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			if (success) {
				baos.write(0x00);
				baos.write(0x0B);
				baos.write(SFID_DATA_CHAIN);
				baos.write(DC_INSERT);
				baos.write(0x05);
				baos.write(0x63);
				baos.write(0x06);
				baos.write((blockSequence >> 24) & 0xFF);
				baos.write((blockSequence >> 16) & 0xFF);
				baos.write((blockSequence >> 8) & 0xFF);
				baos.write(blockSequence & 0xFF);
			} else {
				baos.write(0x00);
				baos.write(0x09);
				baos.write(SFID_DATA_CHAIN);
				baos.write(DC_INSERT);
				baos.write(RESP_NEGATIVE);
				baos.write(0x69);
				baos.write(0x04);
				baos.write((errorCode >> 8) & 0xFF);
				baos.write(errorCode & 0xFF);
			}
			sendStructuredFieldResponse(baos.toByteArray());
		} catch (IOException e) {
		}
	}

	private void sendDCGetResponse(boolean success, int errorCode, byte[] data, int dataLen) {
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			if (success && data != null) {
				int dataLenField = dataLen + 5;
				int responseLen = 2 + 1 + 1 + 1 + 1 + 1 + 4 + 1 + 1 + 1 + 2 + dataLen;
				baos.write((responseLen >> 8) & 0xFF);
				baos.write(responseLen & 0xFF);
				baos.write(SFID_DATA_CHAIN);
				baos.write(DC_GET);
				baos.write(0x05);
				baos.write(0x63);
				baos.write(0x06);
				baos.write((blockSequence >> 24) & 0xFF);
				baos.write((blockSequence >> 16) & 0xFF);
				baos.write((blockSequence >> 8) & 0xFF);
				baos.write(blockSequence & 0xFF);
				baos.write(0xC0);
				baos.write(0x80);
				baos.write(0x61);
				baos.write((dataLenField >> 8) & 0xFF);
				baos.write(dataLenField & 0xFF);
				baos.write(data, 0, dataLen);
			} else {
				baos.write(0x00);
				baos.write(0x09);
				baos.write(SFID_DATA_CHAIN);
				baos.write(DC_GET);
				baos.write(RESP_NEGATIVE);
				baos.write(0x69);
				baos.write(0x04);
				baos.write((errorCode >> 8) & 0xFF);
				baos.write(errorCode & 0xFF);
			}
			sendStructuredFieldResponse(baos.toByteArray());
		} catch (IOException e) {
		}
	}

	private void sendResp(byte op, boolean success, int errorCode) {
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			if (success) {
				baos.write(0x00);
				baos.write(0x05);
				baos.write(SFID_DATA_CHAIN);
				baos.write(op);
				baos.write(RESP_POSITIVE);
			} else {
				baos.write(0x00);
				baos.write(0x09);
				baos.write(SFID_DATA_CHAIN);
				baos.write(op);
				baos.write(RESP_NEGATIVE);
				baos.write(0x69);
				baos.write(0x04);
				baos.write((errorCode >> 8) & 0xFF);
				baos.write(errorCode & 0xFF);
			}
			sendStructuredFieldResponse(baos.toByteArray());
		} catch (IOException e) {
		}
	}

	// =======================================================================
	// 7. UI HELPERS & DIALOGS
	// =======================================================================

	private void showProgressDialog(String title, int max) {
		if (progressDialog != null)
			progressDialog.dispose();
		progressDialog = new JDialog(getParentFrame(), title, false);
		progressDialog.setLayout(new BorderLayout());

		JPanel p = new JPanel(new GridLayout(0, 1));
		p.setBorder(new EmptyBorder(10, 10, 10, 10));

		progressLabel = new JLabel("Initializing...");
		transferProgressBar = new JProgressBar();

		if (max > 0) {
			transferProgressBar.setIndeterminate(false);
			transferProgressBar.setMinimum(0);
			transferProgressBar.setMaximum(max);
			transferProgressBar.setValue(0);
			transferProgressBar.setStringPainted(true);
		} else {
			transferProgressBar.setIndeterminate(true);
		}

		transferStatusLabel = new JLabel("");
		cancelTransferButton = new JButton("Cancel");
		cancelTransferButton.addActionListener(e -> {
			ftState = FileTransferState.IDLE;
			closeProgressDialog();
		});

		p.add(progressLabel);
		p.add(transferProgressBar);
		p.add(transferStatusLabel);
		p.add(cancelTransferButton);

		progressDialog.add(p);
		progressDialog.pack();
		progressDialog.setLocationRelativeTo(getParentFrame());
		progressDialog.setVisible(true);
	}

	private void updateProgressDialog(String msg, String status, int current) {
		SwingUtilities.invokeLater(() -> {
			if (progressLabel != null)
				progressLabel.setText(msg);
			if (transferStatusLabel != null)
				transferStatusLabel.setText(status);
			if (transferProgressBar != null && !transferProgressBar.isIndeterminate()) {
				transferProgressBar.setValue(current);
			}
		});
	}

	private void closeProgressDialog() {
		SwingUtilities.invokeLater(() -> {
			if (progressDialog != null)
				progressDialog.dispose();
		});
	}

	private void showMessageDialog(String msg, String title, boolean isError) {
		JOptionPane.showMessageDialog(getParentFrame(), msg, title,
				isError ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
	}

	public void updateStatusBar() {
		if (statusBar != null)
			statusBar.updatePosition(screenModel.getRows(), screenModel.getCols(), screenModel.getCursorPos());
	}

	// =======================================================================
	// 8. INPUT HANDLING
	// =======================================================================

	public void keyPressed(KeyEvent e) {
	    // === STREAM RECORDER DUMP HOTKEY: Ctrl+Shift+D ===
	    if (e.isControlDown() && e.isShiftDown() && e.getKeyCode() == KeyEvent.VK_D) {
	        dumpStreams();
	        e.consume();
	        return;
	    }
	    // === SCROLL-BACK INTERCEPTION (physical keyboard) ===
	    // Resolve the keystroke to a 3270 AID and compare against the
	    // configured scroll AIDs.  This must run before the existing
	    // Shift+F7 → PF19 logic further down, otherwise that code will
	    // call sendAID() and the keystroke will be sent to the host.
	    if (dataStreamDebugger != null && dataStreamDebugger.isDebugMode()) {
	        int aid = resolveAid(e);
	        if (aid == scrollBackAid) {
	            scrollBackManager.scrollBack();
	            e.consume();
	            return;
	        }
	        if (aid == scrollForwardAid && scrollBackManager.isScrollMode()) {
	            scrollBackManager.scrollForward();
	            e.consume();
	            return;
	        }
	    }

	    // === BLOCK INPUT WHILE IN SCROLL MODE ===
	    if (scrollBackManager != null && scrollBackManager.isScrollMode()) {
	        int keyCode = e.getKeyCode();
	        
	        // User's CLEAR key — exit scroll mode without sending to host.
	        // We look up keyMap rather than hardcoding VK_ESCAPE because the
	        // user may have remapped CLEAR to any physical key via Keyboard Settings.
	        KeyMapping mapping = keyMap.get(keyCode);
	        if (mapping != null && "CLEAR".equals(mapping.description)) {
	            scrollBackManager.forceExit();
	            e.consume();
	            return;
	        }
	        
	        if (keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_DOWN ||
	            keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_RIGHT ||
	            keyCode == KeyEvent.VK_HOME || keyCode == KeyEvent.VK_TAB) {
	            processCursorMovement(e);
	        }
	        e.consume();   // swallow everything else
	        return;
	    }

	    int keyCode = e.getKeyCode();
		if (keyCode == KeyEvent.VK_CONTROL || keyCode == KeyEvent.VK_META || keyCode == KeyEvent.VK_ALT
				|| keyCode == KeyEvent.VK_SHIFT)
			return;
		boolean isModifier = e.isControlDown() || e.isMetaDown();
		if (isModifier) {
			if (e.getKeyCode() == KeyEvent.VK_C) {
				copySelection();
				return;
			}
			if (e.getKeyCode() == KeyEvent.VK_V) {
				pasteFromClipboard();
				return;
			}
			if (e.getKeyCode() == KeyEvent.VK_A) {
				selectAll();
				return;
			}
			if (e.getKeyCode() == KeyEvent.VK_EQUALS) {
				changeFontSize(2);
				return;
			}
			if (e.getKeyCode() == KeyEvent.VK_MINUS) {
				changeFontSize(-2);
				return;
			}
		}
		if (terminalPanel.hasSelection())
			terminalPanel.clearSelection();

		switch (keyCode) {
		case KeyEvent.VK_LEFT:
			moveCursorX(-1);
			return;
		case KeyEvent.VK_RIGHT:
			moveCursorX(1);
			return;
		case KeyEvent.VK_UP:
			moveCursorY(-1);
			return;
		case KeyEvent.VK_DOWN:
			moveCursorY(1);
			return;
		case KeyEvent.VK_HOME:
			screenModel.setCursorPos(0);
			terminalPanel.repaint();
			updateStatusBar();
			return;
		}

		KeyMapping resetMapping = keyMap.get(keyCode);
		if (programCheckLatched && (keyCode == KeyEvent.VK_PAUSE
				|| (resetMapping != null && "RESET".equalsIgnoreCase(resetMapping.description)))) {
			resetProgramCheck();
			return;
		}

		if (keyboardLocked || !connected) {
			if (enableSound)
				Toolkit.getDefaultToolkit().beep();
			return;
		}

		KeyMapping mapping = keyMap.get(keyCode);
		if (mapping != null) {
			if (mapping.aid != null) {
				if ("EraseEOF".equals(mapping.description))
					eraseToEndOfField();
				else
					sendAID(mapping.aid);
				return;
			}
		}

		if (keyCode >= KeyEvent.VK_F1 && keyCode <= KeyEvent.VK_F12) {
			boolean shift = e.isShiftDown();
			int fKey = keyCode - KeyEvent.VK_F1 + 1;
			byte aid;
			if (shift) {
				if (fKey <= 9)
					aid = (byte) (0xC1 + (fKey - 1));
				else if (fKey == 10)
					aid = (byte) 0x4A;
				else if (fKey == 11)
					aid = (byte) 0x4B;
				else
					aid = (byte) 0x4C;
			} else {
				if (fKey <= 9)
					aid = (byte) (AID_PF1 + (fKey - 1));
				else if (fKey == 10)
					aid = (byte) 0x7A;
				else if (fKey == 11)
					aid = (byte) 0x7B;
				else
					aid = (byte) 0x7C;
			}
			sendAID(aid);
			return;
		}

		switch (keyCode) {
		case KeyEvent.VK_ESCAPE:
			screenModel.clearScreen();
			sendAID(AID_CLEAR);
			return;
		case KeyEvent.VK_ENTER:
			if (terminalPanel.hasSelection()) {
				String txt = terminalPanel.getSelectedText();
				if (!txt.isEmpty()) {
					AIManager.getInstance().showChatDialog(getParentFrame(), txt);
					terminalPanel.clearSelection();
					return;
				}
			}
			sendAID(AID_ENTER);
			return;
		case KeyEvent.VK_INSERT:
			toggleInsertMode();
			return;
		case KeyEvent.VK_TAB:
			if (e.isShiftDown())
				tabToPreviousField();
			else
				tabToNextField();
			return;
		case KeyEvent.VK_BACK_SPACE:
			/*
			 * int cPos = screenModel.getCursorPos(); if (!screenModel.isProtected(cPos)) {
			 * moveCursorX(-1); cPos = screenModel.getCursorPos(); if
			 * (!screenModel.isProtected(cPos)) { screenModel.setChar(cPos, ' ');
			 * screenModel.setModified(cPos); terminalPanel.repaint(); } } return;
			 */
			/*
			 * // Bug Fix #1 (Corrected): Check destination protection BEFORE moving if
			 * (keyboardLocked || !connected) return;
			 * 
			 * int currentPos = screenModel.getCursorPos(); int size =
			 * screenModel.getSize();
			 * 
			 * // 1. Calculate the target position to the left // Note: We handle wrapping
			 * manually here to check protection int newPos = (currentPos - 1 + size) %
			 * size;
			 * 
			 * // 2. CRITICAL CHECK: Is the target position protected? // If it is (e.g.,
			 * it's an attribute byte or a label), we must NOT move or delete. if
			 * (screenModel.isProtected(newPos)) { if (enableSound)
			 * Toolkit.getDefaultToolkit().beep(); return; }
			 * 
			 * // 3. Move Cursor screenModel.setCursorPos(newPos);
			 * 
			 * // 4. Shift characters left (Delete logic) int fieldEnd =
			 * screenModel.findNextField(newPos); int p = newPos; while (true) { int next =
			 * (p + 1) % size;
			 * 
			 * // Stop if we hit the start of the next field if (next == fieldEnd) { // Fill
			 * the last character of the field with a null screenModel.setChar(p, '\0');
			 * break; }
			 * 
			 * // Pull the character from the right screenModel.setChar(p,
			 * screenModel.getChar(next)); p = next; }
			 * 
			 * screenModel.setModified(newPos); terminalPanel.repaint(); updateStatusBar();
			 * return;
			 */
			// Bug Fix #1 (Revised): Check for Field Start (Attribute Byte) collision
			if (keyboardLocked || !connected)
				return;

			int currentPos = screenModel.getCursorPos();
			int size = screenModel.getSize();

			// 1. Calculate the target position to the left
			int newPos = (currentPos - 1 + size) % size;

			// 2. CRITICAL CHECK:
			// We cannot backspace if the position to the left is:
			// a) Protected (part of a protected field)
			// b) An Attribute Byte (the start of ANY field). You cannot backspace onto an
			// attribute.
			if (screenModel.isProtected(newPos) || screenModel.isFieldStart(newPos)) {
				if (enableSound)
					Toolkit.getDefaultToolkit().beep();
				return;
			}

			// 3. Move Cursor
			screenModel.setCursorPos(newPos);

			// 4. Shift characters left (Delete logic)
			// We start shifting FROM the new cursor position (overwriting the char we just
			// backspaced onto)
			int fieldEnd = screenModel.findNextField(newPos);
			int p = newPos;
			while (true) {
				int next = (p + 1) % size;

				// Stop if we hit the start of the next field
				if (next == fieldEnd) {
					// Fill the last character of the field with a null
					screenModel.setChar(p, '\0');
					break;
				}

				// Pull the character from the right
				screenModel.setChar(p, screenModel.getChar(next));
				p = next;
			}

			screenModel.setModified(newPos);
			terminalPanel.repaint();
			updateStatusBar();
			return;
		}
	}
	
	/**
	 * Given a KeyEvent, return the 3270 AID it would produce, or -1 if it
	 * does not map to a PF key.
	 *
	 * PF_AID[] is zero-indexed PF1–PF24, so:
	 *   unshifted F1–F12  →  PF_AID[fKey - 1]       (indices 0–11,  PF1–PF12)
	 *   shifted   F1–F12  →  PF_AID[fKey + 11]      (indices 12–23, PF13–PF24)
	 */
	private int resolveAid(KeyEvent e) {
	    int keyCode = e.getKeyCode();

	    if (keyCode >= KeyEvent.VK_F1 && keyCode <= KeyEvent.VK_F12) {
	        int fKey = keyCode - KeyEvent.VK_F1 + 1;   // 1-based: 1..12
	        int pfIndex = e.isShiftDown() ? (fKey + 11) : (fKey - 1);
	        return PF_AID[pfIndex];
	    }

	    // Not a PF key
	    return -1;
	}
	
	/**
	 * Given a KeyEvent, return the 3270 AID it would produce, or -1 if it
	 * does not map to a PF key.
	 * This mirrors the logic already in keyPressed() so we can compare
	 * against scroll-key AIDs before the rest of that method runs.
	 */
	private int resolveAidOld(KeyEvent e) {
	    int keyCode = e.getKeyCode();

	    // --- F1-F12 (unshifted = PF1-12, shifted = PF13-24) ---
	    if (keyCode >= KeyEvent.VK_F1 && keyCode <= KeyEvent.VK_F12) {
	        int fKey = keyCode - KeyEvent.VK_F1 + 1;   // 1-based: 1..12
	        if (e.isShiftDown()) {
	            // PF13-PF24
	            if (fKey <= 9)  return 0xC1 + (fKey - 1);   // PF13(0xC1)..PF21(0xC9)
	            if (fKey == 10) return 0x4A;                  // PF22
	            if (fKey == 11) return 0x4B;                  // PF23
	            return 0x4C;                                  // PF24
	        } else {
	            // PF1-PF12
	            if (fKey <= 9)  return 0xF1 + (fKey - 1);   // PF1(0xF1)..PF9(0xF9)
	            if (fKey == 10) return 0x7A;                  // PF10
	            if (fKey == 11) return 0x7B;                  // PF11
	            return 0x7C;                                  // PF12
	        }
	    }

	    // Not a PF key
	    return -1;
	}

	/**
	 * Process cursor movement in scroll-back mode. Updates cursor position and
	 * status bar but doesn't send to host.
	 * 
	 * @param e The KeyEvent
	 */
	private void processCursorMovement(KeyEvent e) {
		int pos = screenModel.getCursorPos();
		int cols = screenModel.getCols();
		int size = screenModel.getSize();

		switch (e.getKeyCode()) {
		case KeyEvent.VK_UP:
			pos = (pos - cols + size) % size;
			break;
		case KeyEvent.VK_DOWN:
			pos = (pos + cols) % size;
			break;
		case KeyEvent.VK_LEFT:
			pos = (pos - 1 + size) % size;
			break;
		case KeyEvent.VK_RIGHT:
			pos = (pos + 1) % size;
			break;
		case KeyEvent.VK_HOME:
			pos = 0;
			break;
		case KeyEvent.VK_TAB:
			// Find next field (reuse existing logic if available)
			// If you have a findNextField() method, use it:
			// pos = findNextField(pos, true);
			// Otherwise, simple tab behavior:
			pos = ((pos / cols) * cols) + cols; // Move to start of next row
			if (pos >= size)
				pos = 0;
			break;
		}

		screenModel.setCursorPos(pos);
		terminalPanel.repaint();
		updateStatusBar();
	}

	public void keyTyped(KeyEvent e) {
		if (keyboardLocked || !connected)
			return;
		char c = e.getKeyChar();
		KeyMapping mapping = keyMap.get(e.getKeyCode());
		if (mapping != null && mapping.aid == null)
			c = mapping.character;
		c = inputCharMap.getOrDefault(c, c);
		if (c < 32 || c > 126)
			return;
		int cPos = screenModel.getCursorPos();
		if (!screenModel.isProtected(cPos)) {
			if (insertMode) {
				int fieldStart = screenModel.findFieldStart(cPos);
				int end = screenModel.findNextField(fieldStart);
				int last = end - 1;
				if (screenModel.isFieldStart(last))
					last--;
				char lc = screenModel.getChar(last);
				if (lc != '\0' && lc != ' ') {
					if (enableSound)
						Toolkit.getDefaultToolkit().beep();
					return;
				}
				for (int i = last; i > cPos; i--) {
					if (!screenModel.isFieldStart(i) && !screenModel.isFieldStart(i - 1))
						screenModel.setChar(i, screenModel.getChar(i - 1));
				}
			}
			screenModel.setChar(cPos, c);
			screenModel.setModified(cPos);
			moveCursorX(1);
			if (autoAdvance && screenModel.isFieldStart(screenModel.getCursorPos()))
				tabToNextField();
			terminalPanel.repaint();
		} else if (enableSound)
			Toolkit.getDefaultToolkit().beep();
	}

	public void keyReleased(KeyEvent e) {
	}

	private void moveCursorX(int delta) {
		// Bug Fix #2: Wrap cursor linearly across the entire screen.
		// This ensures that moving Right at the end of a line wraps to the start
		// of the next line, and moving Right at the bottom-right of the screen
		// wraps to the top-left (Row 1, Col 1).

		int size = screenModel.getSize();

		// 1. Calculate new absolute position
		// Use modulo to handle the wrap-around at the very end of the buffer
		int newPos = (screenModel.getCursorPos() + delta) % size;

		// 2. Handle Java's modulo behavior for negative numbers
		// (If we are at 0 and move -1, Java returns -1, we want size-1)
		if (newPos < 0) {
			newPos += size;
		}

		// 3. Apply
		screenModel.setCursorPos(newPos);
		terminalPanel.repaint();
		updateStatusBar();
	}

	private void moveCursorXPrior(int delta) {
		// Bug Fix #2: Wrap to next line when moving right, prev line when moving left
		int size = screenModel.getSize();

		// Add delta to current position (modulo size handles wrapping lines)
		int newPos = (screenModel.getCursorPos() + delta) % size;

		// Handle negative results (Java modulo can return negative for negative inputs)
		if (newPos < 0)
			newPos += size;

		screenModel.setCursorPos(newPos);
		terminalPanel.repaint();
		updateStatusBar();
	}

	private void moveCursorXOld(int delta) {
		int cols = screenModel.getCols();
		int currentRow = screenModel.getCursorPos() / cols;
		int currentCol = screenModel.getCursorPos() % cols;
		int newCol = ((currentCol + delta) % cols + cols) % cols;
		screenModel.setCursorPos(currentRow * cols + newCol);
		terminalPanel.repaint();
		updateStatusBar();
	}

	private void moveCursorY(int delta) {
		int rows = screenModel.getRows();
		int cols = screenModel.getCols();
		int currentRow = screenModel.getCursorPos() / cols;
		int currentCol = screenModel.getCursorPos() % cols;
		int newRow = ((currentRow + delta) % rows + rows) % rows;
		screenModel.setCursorPos(newRow * cols + currentCol);
		terminalPanel.repaint();
		updateStatusBar();
	}

	public void tabToNextField() {
		int start = screenModel.getCursorPos();
		int p = start;
		int sz = screenModel.getSize();
		do {
			p = (p + 1) % sz;
			if (screenModel.isFieldStart(p) && (screenModel.getAttr(p) & 0x20) == 0) {
				screenModel.setCursorPos((p + 1) % sz);
				terminalPanel.repaint();
				updateStatusBar();
				return;
			}
		} while (p != start);
		screenModel.setCursorPos(start);
		terminalPanel.repaint();
		updateStatusBar();
	}

	public void tabToPreviousField() {
		int start = screenModel.getCursorPos();
		int p = start;
		int sz = screenModel.getSize();
		do {
			p = (p - 1 + sz) % sz;
			if (screenModel.isFieldStart(p) && (screenModel.getAttr(p) & 0x20) == 0) {
				screenModel.setCursorPos((p + 1) % sz);
				terminalPanel.repaint();
				updateStatusBar();
				return;
			}
		} while (p != start);
		screenModel.setCursorPos(start);
		terminalPanel.repaint();
		updateStatusBar();
	}

	public void eraseToEndOfField() {
		int p = screenModel.getCursorPos();
		if (screenModel.isProtected(p))
			return;
		int end = screenModel.findNextField(p);
		int sz = screenModel.getSize();
		for (int i = p; i != end && !screenModel.isFieldStart(i); i = (i + 1) % sz)
			screenModel.setChar(i, '\0');
		screenModel.setModified(p);
		terminalPanel.repaint();
		updateStatusBar();
	}

	public void copySelection() {
		String txt = terminalPanel.getSelectedText();
		if (txt.isEmpty())
			return;
		try {
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(txt), null);
			statusBar.setStatus("Copied to clipboard");
			terminalPanel.clearSelection();
		} catch (Exception e) {
		}
	}

	public void pasteFromClipboard() {
		try {
			String text = (String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
			if (text == null)
				return;
			
			// Normalize CRLF (\r\n) and standalone CR (\r) to LF (\n)
		    String normalized = text.replace("\r\n", "\n").replace('\r', '\n');
			
			for (char c : normalized.toCharArray()) {
				if (c == '\n') {
					tabToNextField();
					continue;
				}
				if (c < 32)
					continue;
				int p = screenModel.getCursorPos();
				if (!screenModel.isProtected(p)) {
					screenModel.setChar(p, c);
					screenModel.setModified(p);
					moveCursorX(1);
				} else
					tabToNextField();
			}
			terminalPanel.repaint();
		} catch (Exception e) {
		}
	}

	public void selectAll() {
		terminalPanel.selectAll();
	}

	public String getSelectedText() {
		return terminalPanel.getSelectedText();
	}

	private void clearSelection() {
		terminalPanel.clearSelection();
	}

	// -----------------------------------------------------------------------
	// NEW: Smart Window Resizing Logic
	// -----------------------------------------------------------------------
	// NEW: Setter for the Emulator to toggle modes
	public void setAutoFitOnResize(boolean b) {
		this.autoFitOnResize = b;
		// If switching TO AutoFit (Tiles), force a fit immediately
		if (b && scrollPane != null && scrollPane.getWidth() > 0) {
			terminalPanel.fitToSize(scrollPane.getWidth(), scrollPane.getHeight());
		}
	}

	// UPDATED: Ensure this is public so TN3270Emulator can call it
	/**
	 * Snaps the Window to fit the Terminal Content.
	 * 
	 * REGRESSION NOTE: LOOP PREVENTION & SCREEN BOUNDS Used when the User changes
	 * Font Size manually. We resize the Container to fit the Font, rather than
	 * resizing the Font to fit the Container.
	 * 
	 * Critical Logic: 1. isProgrammaticResize: We set this flag to TRUE before
	 * calling window.pack(). This prevents our 'componentResized' listener from
	 * firing and triggering the Auto-Fit logic, which would calculate a new font
	 * and undo the user's selection. 2. Screen Bounds: We clamp the new size to the
	 * user's screen resolution to ensure the window doesn't grow beyond the monitor
	 * edges.
	 * 
	 * Regression: Ghost Scrollbars on Session Start/Clear Issue: Vertical and
	 * horizontal scrollbars were appearing immediately after a new session
	 * connected or after a CLEAR key was pressed, even though the window appeared
	 * large enough to fit the content. Cause: A race condition between Java Swing's
	 * layout manager and the High-DPI font rendering. The pack() method calculated
	 * the window size using integer math, while the text rendering used fractional
	 * metrics. This often resulted in the content being 1-2 pixels larger than the
	 * calculated viewport, triggering the JScrollPane to display scrollbars. Fix:
	 * Updated TN3270Session.snapWindow() to temporarily disable scrollbar policies
	 * during the layout calculation and added a 4-pixel safety buffer to the final
	 * window dimensions to absorb rounding errors. Added explicit validate() calls
	 * during session initialization to ensure the layout is current before sizing.
	 */
	public void snapWindow() {
		Window window = SwingUtilities.getWindowAncestor(this);
		if (window == null || !window.isDisplayable())
			return;

		isProgrammaticResize = true;
		try {
			// 1. SAVE & DISABLE POLICIES
			// We force scrollbars to NEVER so pack() calculates the tightest possible
			// window size around the content without reserving space for bars.
			int vPolicy = scrollPane.getVerticalScrollBarPolicy();
			int hPolicy = scrollPane.getHorizontalScrollBarPolicy();

			scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
			scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

			// 2. PACK (Calculate size based purely on content)
			window.pack();

			// 3. RESTORE POLICIES
			scrollPane.setVerticalScrollBarPolicy(vPolicy);
			scrollPane.setHorizontalScrollBarPolicy(hPolicy);

			// 4. ADD SAFETY BUFFER & CLAMP
			// We add +4 pixels (width/height) to handle High-DPI font rounding errors.
			// This ensures the viewport is slightly larger than the content,
			// preventing "AS_NEEDED" scrollbars from appearing.
			int w = window.getWidth() + 4;
			int h = window.getHeight() + 4;

			GraphicsConfiguration gc = window.getGraphicsConfiguration();
			Rectangle screenBounds = gc.getBounds();
			Insets screenInsets = Toolkit.getDefaultToolkit().getScreenInsets(gc);

			int maxWidth = screenBounds.width - screenInsets.left - screenInsets.right;
			int maxHeight = screenBounds.height - screenInsets.top - screenInsets.bottom;

			w = Math.min(w, maxWidth);
			h = Math.min(h, maxHeight);

			// 5. APPLY
			if (w != window.getWidth() || h != window.getHeight()) {
				window.setSize(w, h);
			}
		} catch (Exception e) {
			// Ignore race conditions during init
		} finally {
			SwingUtilities.invokeLater(() -> isProgrammaticResize = false);
		}
	}

	public void snapWindowPrior() {
		Window window = SwingUtilities.getWindowAncestor(this);
		if (window == null || !window.isDisplayable())
			return;

		isProgrammaticResize = true;
		try {
			// 1. Pack to preferred size (Calculated by Layout Manager)
			window.pack();

			// 2. CRITICAL FIX: Add a tiny buffer (2px) to width/height.
			// This absorbs high-DPI font rounding errors that cause
			// the JScrollPane to think it needs scrollbars.
			int w = window.getWidth() + 2;
			int h = window.getHeight() + 2;

			// 3. Clamp to Screen Bounds (Existing logic)
			GraphicsConfiguration gc = window.getGraphicsConfiguration();
			Rectangle screenBounds = gc.getBounds();
			Insets screenInsets = Toolkit.getDefaultToolkit().getScreenInsets(gc);

			int maxWidth = screenBounds.width - screenInsets.left - screenInsets.right;
			int maxHeight = screenBounds.height - screenInsets.top - screenInsets.bottom;

			w = Math.min(w, maxWidth);
			h = Math.min(h, maxHeight);

			// 4. Apply Size
			window.setSize(w, h);

		} catch (Exception e) {
			// Ignore race conditions during init
		} finally {
			SwingUtilities.invokeLater(() -> isProgrammaticResize = false);
		}
	}

	public void snapWindowOld() {
		Window window = SwingUtilities.getWindowAncestor(this);
		if (window == null || !window.isDisplayable())
			return;

		isProgrammaticResize = true;
		try {
			window.pack();

			GraphicsConfiguration gc = window.getGraphicsConfiguration();
			Rectangle screenBounds = gc.getBounds();
			Insets screenInsets = Toolkit.getDefaultToolkit().getScreenInsets(gc);

			int maxWidth = screenBounds.width - screenInsets.left - screenInsets.right;
			int maxHeight = screenBounds.height - screenInsets.top - screenInsets.bottom;

			int newW = Math.min(window.getWidth(), maxWidth);
			int newH = Math.min(window.getHeight(), maxHeight);

			if (newW != window.getWidth() || newH != window.getHeight()) {
				window.setSize(newW, newH);
			}
		} catch (Exception e) {
			// Ignore race conditions during init
		} finally {
			SwingUtilities.invokeLater(() -> isProgrammaticResize = false);
		}
	}

	// --- SMART WINDOW RESIZE LOGIC ---
	private void changeFontSize(int delta) {
		if (terminalPanel == null)
			return;

		int currentSize = terminalPanel.getTerminalFont().getSize();
		int newSize = currentSize + delta;

		if (newSize < 6)
			newSize = 6;
		if (newSize > 72)
			newSize = 72;

		if (newSize != currentSize) {
			// 1. TEMPORARILY REMOVE LISTENER
			// This prevents the "Auto-Fit" logic from fighting our manual change
			// when the window size snaps or clamps to screen bounds.
			removeComponentListener(resizeListener);

			try {
				// 2. Set Font
				terminalPanel.setFont(new Font("Monospaced", Font.PLAIN, newSize));
				statusBar.setStatus("Font size set to " + newSize + "pt");

				// 3. Snap Window to Content
				/*
				 * Window window = SwingUtilities.getWindowAncestor(this); if (window != null &&
				 * window.isDisplayable()) { window.pack();
				 * 
				 * // Constrain to Screen GraphicsConfiguration gc =
				 * window.getGraphicsConfiguration(); Rectangle bounds = gc.getBounds(); Insets
				 * insets = Toolkit.getDefaultToolkit().getScreenInsets(gc); int maxW =
				 * bounds.width - insets.left - insets.right; int maxH = bounds.height -
				 * insets.top - insets.bottom;
				 * 
				 * int w = Math.min(window.getWidth(), maxW); int h =
				 * Math.min(window.getHeight(), maxH);
				 * 
				 * if (w != window.getWidth() || h != window.getHeight()) { window.setSize(w,
				 * h); } }
				 */
				SwingUtilities.invokeLater(this::snapWindow);
			} finally {
				// 4. RESTORE LISTENER (Deferred)
				// We use invokeLater to ensure all resize events from the 'pack/setSize'
				// have flushed through the system before we start listening again.
				SwingUtilities.invokeLater(() -> addComponentListener(resizeListener));
			}
		}
	}

	public void toggleInsertMode() {
		insertMode = !insertMode;
		if (insertMode) {
			terminalPanel.setCursorStyle(TerminalPanel.CursorStyle.UNDERSCORE);
			statusBar.setStatus("Insert Mode");
		} else {
			terminalPanel.setCursorStyle(TerminalPanel.CursorStyle.BLOCK);
			statusBar.setStatus("Overwrite Mode");
		}
		terminalPanel.repaint();
	}

	public void showFontSizeDialog() {
		JDialog dialog = new JDialog(getParentFrame(), "Terminal Font Size", true);
		dialog.setLayout(new BorderLayout(10, 10));
		JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
		mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
		JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
		JLabel lbl = new JLabel("Size (pt):");
		int currentSize = terminalPanel.getTerminalFont().getSize();
		JSpinner spinner = new JSpinner(new SpinnerNumberModel(currentSize, 6, 72, 1));
		JSlider slider = new JSlider(6, 48, currentSize);
		spinner.addChangeListener(e -> slider.setValue((Integer) spinner.getValue()));
		slider.addChangeListener(e -> spinner.setValue(slider.getValue()));
		controls.add(lbl);
		controls.add(spinner);
		controls.add(slider);
		JTextArea preview = new JTextArea("  Local VM  \n  READY...  ");
		preview.setFont(terminalPanel.getTerminalFont());
		preview.setBackground(screenModel.getScreenBackground());
		preview.setForeground(screenModel.getDefaultForeground());
		preview.setEditable(false);
		preview.setBorder(new LineBorder(Color.GRAY));
		slider.addChangeListener(e -> {
			int s = slider.getValue();
			preview.setFont(new Font("Monospaced", Font.PLAIN, s));
		});
		mainPanel.add(controls, BorderLayout.NORTH);
		mainPanel.add(new JScrollPane(preview), BorderLayout.CENTER);
		JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton ok = new JButton("Apply");
		JButton cancel = new JButton("Cancel");

		// --- FIX: Wrap logic in try-finally to ensure dialog closes ---
		ok.addActionListener(e -> {
			try {
				int newSize = (Integer) spinner.getValue();
				int delta = newSize - terminalPanel.getTerminalFont().getSize();
				changeFontSize(delta);
			} catch (Exception ex) {
				ex.printStackTrace(); // Log the hidden error
			} finally {
				dialog.dispose();
			}
		});

		cancel.addActionListener(e -> dialog.dispose());
		btnPanel.add(cancel);
		btnPanel.add(ok);
		dialog.add(mainPanel, BorderLayout.CENTER);
		dialog.add(btnPanel, BorderLayout.SOUTH);
		dialog.pack();
		dialog.setSize(400, 300);
		dialog.setLocationRelativeTo(getParentFrame());
		dialog.setVisible(true);
	}

	@SuppressWarnings("unchecked")
	public void showColorSchemeDialog() {
		JDialog dialog = new JDialog(getParentFrame(), "Color Settings", true);
		dialog.setLayout(new BorderLayout());

		JPanel mainPanel = new JPanel(new GridBagLayout());
		mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

		JScrollPane scrollWrapper = new JScrollPane(mainPanel);
		scrollWrapper.setBorder(null);
		scrollWrapper.getVerticalScrollBar().setUnitIncrement(16);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.weightx = 1.0;
		gbc.gridx = 0;
		gbc.gridy = 0;

		// ==========================================
		// 1. PRESETS & SAVING SECTION
		// ==========================================
		/*
		 * JPanel presetPanel = new JPanel(new BorderLayout(5, 0));
		 * presetPanel.setBorder(BorderFactory.createTitledBorder("Themes"));
		 * 
		 * JComboBox<String> schemeBox = new JComboBox<>(); // Sort keys to make finding
		 * schemes easier
		 * COLOR_SCHEMES.keySet().stream().sorted().forEach(schemeBox::addItem);
		 * 
		 * JButton applyPreset = new JButton("Load"); applyPreset.addActionListener(e ->
		 * { applyColorScheme((String) schemeBox.getSelectedItem()); // Repaint to show
		 * changes immediately, but keep dialog open terminalPanel.repaint(); });
		 * 
		 * // NEW: Save As Button JButton savePreset = new JButton("Save As...");
		 * savePreset.addActionListener(e -> { String name =
		 * JOptionPane.showInputDialog(dialog, "Enter a name for this color scheme:",
		 * "Save Scheme", JOptionPane.PLAIN_MESSAGE); if (name != null &&
		 * !name.trim().isEmpty()) { name = name.trim(); // 1. Capture current state
		 * ColorScheme newScheme = new ColorScheme( screenModel.getScreenBackground(),
		 * screenModel.getDefaultForeground(), screenModel.getCursorColor(),
		 * screenModel.getPalette().clone() // Deep copy the array );
		 * 
		 * // 2. Update Memory COLOR_SCHEMES.put(name, newScheme);
		 * 
		 * // 3. Persist to Disk (Read-Modify-Write pattern) try { Map<String,
		 * ColorScheme> customSchemes = new HashMap<>(); File f = new File(COLORS_FILE);
		 * if (f.exists()) { try (ObjectInputStream ois = new ObjectInputStream(new
		 * FileInputStream(f))) { customSchemes = (Map<String, ColorScheme>)
		 * ois.readObject(); } catch (Exception ex) {} } customSchemes.put(name,
		 * newScheme);
		 * 
		 * try (ObjectOutputStream oos = new ObjectOutputStream(new
		 * FileOutputStream(f))) { oos.writeObject(customSchemes); }
		 * 
		 * // 4. Update UI if
		 * (((DefaultComboBoxModel<String>)schemeBox.getModel()).getIndexOf(name) == -1)
		 * { schemeBox.addItem(name); } schemeBox.setSelectedItem(name);
		 * JOptionPane.showMessageDialog(dialog, "Scheme '" + name +
		 * "' saved successfully.");
		 * 
		 * } catch (Exception ex) { JOptionPane.showMessageDialog(dialog,
		 * "Error saving scheme: " + ex.getMessage(), "Error",
		 * JOptionPane.ERROR_MESSAGE); } } });
		 * 
		 * JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		 * btnPanel.add(applyPreset); btnPanel.add(Box.createHorizontalStrut(5));
		 * btnPanel.add(savePreset);
		 * 
		 * presetPanel.add(schemeBox, BorderLayout.CENTER); presetPanel.add(btnPanel,
		 * BorderLayout.EAST);
		 * 
		 * mainPanel.add(presetPanel, gbc);
		 */

		// ==========================================
		// 1. PRESETS & SAVING SECTION
		// ==========================================
		JPanel presetPanel = new JPanel(new BorderLayout(5, 0));
		presetPanel.setBorder(BorderFactory.createTitledBorder("Themes"));

		JComboBox<String> schemeBox = new JComboBox<>();
		// Sort keys to make finding schemes easier
		COLOR_SCHEMES.keySet().stream().sorted().forEach(schemeBox::addItem);

		JButton applyPreset = new JButton("Load");
		applyPreset.addActionListener(e -> {
			applyColorScheme((String) schemeBox.getSelectedItem());
			terminalPanel.repaint();
		});

		// NEW: Set Default Button
		JButton setDefaultBtn = new JButton("Set Default");
		setDefaultBtn.addActionListener(e -> {
			String selected = (String) schemeBox.getSelectedItem();
			try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(DEFAULT_SCHEME_FILE))) {
				pw.println(selected);
				JOptionPane.showMessageDialog(dialog,
						"'" + selected
								+ "' is now the default color scheme.\nIt will load automatically for new sessions.",
						"Default Saved", JOptionPane.INFORMATION_MESSAGE);
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(dialog, "Failed to save default: " + ex.getMessage(), "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		});

		JButton savePreset = new JButton("Save As...");
		savePreset.addActionListener(e -> {
			String name = JOptionPane.showInputDialog(dialog, "Enter a name for this color scheme:", "Save Scheme",
					JOptionPane.PLAIN_MESSAGE);
			if (name != null && !name.trim().isEmpty()) {
				name = name.trim();
				// 1. Capture current state
				ColorScheme newScheme = new ColorScheme(screenModel.getScreenBackground(),
						screenModel.getDefaultForeground(), screenModel.getCursorColor(),
						screenModel.getPalette().clone());

				// 2. Update Memory
				COLOR_SCHEMES.put(name, newScheme);

				// 3. Persist to Disk
				try {
					Map<String, ColorScheme> customSchemes = new HashMap<>();
					File f = new File(COLORS_FILE);
					if (f.exists()) {
						try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
							customSchemes = (Map<String, ColorScheme>) ois.readObject();
						} catch (Exception ex) {
						}
					}
					customSchemes.put(name, newScheme);
					try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(f))) {
						oos.writeObject(customSchemes);
					}

					// 4. Update UI
					if (((DefaultComboBoxModel<String>) schemeBox.getModel()).getIndexOf(name) == -1) {
						schemeBox.addItem(name);
					}
					schemeBox.setSelectedItem(name);
					JOptionPane.showMessageDialog(dialog, "Scheme '" + name + "' saved successfully.");

				} catch (Exception ex) {
					JOptionPane.showMessageDialog(dialog, "Error saving scheme: " + ex.getMessage(), "Error",
							JOptionPane.ERROR_MESSAGE);
				}
			}
		});

		JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
		btnPanel.add(applyPreset);
		btnPanel.add(setDefaultBtn); // Add the new button here
		btnPanel.add(savePreset);

		presetPanel.add(schemeBox, BorderLayout.CENTER);
		presetPanel.add(btnPanel, BorderLayout.EAST);

		mainPanel.add(presetPanel, gbc);

		// ==========================================
		// 2. GLOBAL COLORS
		// ==========================================
		gbc.gridy++;
		JPanel globalPanel = new JPanel(new GridLayout(1, 3, 5, 5));
		globalPanel.setBorder(BorderFactory.createTitledBorder("Global Settings"));

		// Helper for Custom Color Dialogs
		java.awt.event.ActionListener colorEditor = evt -> {
			JButton source = (JButton) evt.getSource();
			String title = source.getText();
			Color initial;

			if (title.equals("Background"))
				initial = screenModel.getScreenBackground();
			else if (title.equals("Default Text"))
				initial = screenModel.getDefaultForeground();
			else
				initial = screenModel.getCursorColor();

			// Use the CUSTOM PREVIEW logic for Globals too
			JColorChooser chooser = new JColorChooser(initial);
			JPanel customPreview = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER));
			customPreview.setBackground(Color.BLACK);
			customPreview.setPreferredSize(new Dimension(300, 60));

			JLabel previewLabel = new JLabel("Sample Text 123");
			previewLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
			// If editing Background, we change the panel BG. If Text, we change Label FG.
			boolean isBgEdit = title.equals("Background");

			if (isBgEdit) {
				previewLabel.setForeground(Color.GREEN);
				customPreview.setBackground(initial);
			} else {
				previewLabel.setForeground(initial);
				// If editing cursor/text, ensure background is distinct
				customPreview.setBackground(screenModel.getScreenBackground());
			}

			customPreview.add(previewLabel);
			chooser.setPreviewPanel(customPreview);

			chooser.getSelectionModel().addChangeListener(e -> {
				if (isBgEdit)
					customPreview.setBackground(chooser.getColor());
				else
					previewLabel.setForeground(chooser.getColor());
			});

			JDialog d = JColorChooser.createDialog(dialog, "Edit " + title, true, chooser, e -> {
				Color c = chooser.getColor();
				if (c != null) {
					if (isBgEdit) {
						screenModel.setScreenBackground(c);
						terminalPanel.setBackground(c);
						if (scrollPane != null && scrollPane.getViewport() != null)
							scrollPane.getViewport().setBackground(c);
					} else if (title.equals("Default Text")) {
						screenModel.setDefaultForeground(c);
						terminalPanel.setForeground(c);
					} else {
						screenModel.setCursorColor(c);
					}
					terminalPanel.repaint();
				}
			}, null);
			d.setVisible(true);
		};

		JButton btnBg = new JButton("Background");
		btnBg.addActionListener(colorEditor);
		JButton btnFg = new JButton("Default Text");
		btnFg.addActionListener(colorEditor);
		JButton btnCur = new JButton("Cursor");
		btnCur.addActionListener(colorEditor);

		globalPanel.add(btnBg);
		globalPanel.add(btnFg);
		globalPanel.add(btnCur);
		mainPanel.add(globalPanel, gbc);

		// ==========================================
		// 3. 3270 PALETTE TUNER
		// ==========================================
		gbc.gridy++;
		JPanel palettePanel = new JPanel(new GridBagLayout());
		palettePanel.setBorder(BorderFactory.createTitledBorder("3270 Extended Palette (Host Colors)"));

		String[] colorNames = { "N/A", "Blue", "Red", "Pink", "Green", "Turquoise", "Yellow", "White" };
		Color[] currentPalette = screenModel.getPalette();

		GridBagConstraints pGbc = new GridBagConstraints();
		pGbc.fill = GridBagConstraints.HORIZONTAL;
		pGbc.insets = new Insets(2, 2, 2, 2);

		for (int i = 1; i <= 7; i++) {
			final int colorIndex = i;
			pGbc.gridy = i - 1;

			// Label
			pGbc.gridx = 0;
			pGbc.weightx = 0.0;
			palettePanel.add(new JLabel(colorNames[i] + ": "), pGbc);

			// Preview (Text on Black)
			pGbc.gridx = 1;
			pGbc.weightx = 1.0;
			JLabel preview = new JLabel(" THE QUICK BROWN FOX ", SwingConstants.CENTER);
			preview.setOpaque(true);
			preview.setBackground(Color.BLACK);
			preview.setForeground(currentPalette[i]);
			preview.setBorder(new LineBorder(Color.GRAY));
			palettePanel.add(preview, pGbc);

			// Edit Button
			pGbc.gridx = 2;
			pGbc.weightx = 0.0;
			JButton changeBtn = new JButton("Edit...");
			changeBtn.setPreferredSize(new Dimension(70, 24));

			changeBtn.addActionListener(e -> {
				Color initial = screenModel.getPalette()[colorIndex];

				// Custom Preview Logic (Corrected per your request)
				JColorChooser chooser = new JColorChooser(initial);
				JPanel customPreview = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER));
				customPreview.setBackground(Color.BLACK);
				customPreview.setPreferredSize(new Dimension(300, 60));

				JLabel pLabel = new JLabel("Sample Text 123");
				pLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
				pLabel.setForeground(initial);

				customPreview.add(pLabel);
				chooser.setPreviewPanel(customPreview);

				chooser.getSelectionModel().addChangeListener(evt -> {
					pLabel.setForeground(chooser.getColor());
				});

				java.awt.event.ActionListener okAction = evt -> {
					Color newC = chooser.getColor();
					if (newC != null) {
						screenModel.getPalette()[colorIndex] = newC;
						preview.setForeground(newC);
						terminalPanel.repaint();
					}
				};

				JDialog d = JColorChooser.createDialog(dialog, "Edit " + colorNames[colorIndex], true, chooser,
						okAction, null);
				d.setVisible(true);
			});
			palettePanel.add(changeBtn, pGbc);
		}

		mainPanel.add(palettePanel, gbc);

		// Footer
		JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton close = new JButton("Close");
		close.addActionListener(e -> dialog.dispose());
		footer.add(close);

		dialog.add(scrollWrapper, BorderLayout.CENTER);
		dialog.add(footer, BorderLayout.SOUTH);

		dialog.pack();
		dialog.setSize(new Dimension(dialog.getWidth() + 30, Math.min(650, dialog.getHeight())));
		dialog.setLocationRelativeTo(getParentFrame());
		dialog.setVisible(true);
	}

	public void showColorSchemeDialogPrior() {
		JDialog dialog = new JDialog(getParentFrame(), "Color Settings", true);
		dialog.setLayout(new BorderLayout());

		// Main Scrollable Container (in case the list gets long on small screens)
		JPanel mainPanel = new JPanel(new GridBagLayout());
		mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

		JScrollPane scrollWrapper = new JScrollPane(mainPanel);
		scrollWrapper.setBorder(null);
		scrollWrapper.getVerticalScrollBar().setUnitIncrement(16);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.weightx = 1.0;
		gbc.gridx = 0;
		gbc.gridy = 0;

		// ==========================================
		// 1. PRESETS SECTION
		// ==========================================
		JPanel presetPanel = new JPanel(new BorderLayout(5, 0));
		presetPanel.setBorder(BorderFactory.createTitledBorder("Themes"));

		JComboBox<String> schemeBox = new JComboBox<>();
		schemeBox.addItem("Green on Black (Classic)");
		schemeBox.addItem("White on Black");
		schemeBox.addItem("Amber on Black");
		schemeBox.addItem("Green on Dark Green");
		schemeBox.addItem("IBM 3270 Blue");
		schemeBox.addItem("Solarized Dark");

		JButton applyPreset = new JButton("Load Theme");
		applyPreset.addActionListener(e -> {
			applyColorScheme((String) schemeBox.getSelectedItem());
			// We must close and reopen (or refresh) the dialog to reflect
			// the new theme colors in the customizers below, but simply
			// repainting the terminal is enough for the user.
			dialog.dispose();
		});

		presetPanel.add(schemeBox, BorderLayout.CENTER);
		presetPanel.add(applyPreset, BorderLayout.EAST);

		mainPanel.add(presetPanel, gbc);

		// ==========================================
		// 2. GLOBAL COLORS (Background/Cursor)
		// ==========================================
		gbc.gridy++;
		JPanel globalPanel = new JPanel(new GridLayout(1, 3, 5, 5));
		globalPanel.setBorder(BorderFactory.createTitledBorder("Global Settings"));

		JButton btnBg = new JButton("Background");
		btnBg.addActionListener(e -> {
			Color newC = JColorChooser.showDialog(dialog, "Screen Background", screenModel.getScreenBackground());
			if (newC != null) {
				screenModel.setScreenBackground(newC);
				terminalPanel.setBackground(newC);
				if (scrollPane != null && scrollPane.getViewport() != null)
					scrollPane.getViewport().setBackground(newC);
				terminalPanel.repaint();
			}
		});

		JButton btnFg = new JButton("Default Text");
		btnFg.addActionListener(e -> {
			Color newC = JColorChooser.showDialog(dialog, "Default Text (Unformatted)",
					screenModel.getDefaultForeground());
			if (newC != null) {
				screenModel.setDefaultForeground(newC);
				terminalPanel.setForeground(newC);
				terminalPanel.repaint();
			}
		});

		JButton btnCur = new JButton("Cursor");
		btnCur.addActionListener(e -> {
			Color newC = JColorChooser.showDialog(dialog, "Cursor Color", screenModel.getCursorColor());
			if (newC != null) {
				screenModel.setCursorColor(newC);
				terminalPanel.repaint();
			}
		});

		globalPanel.add(btnBg);
		globalPanel.add(btnFg);
		globalPanel.add(btnCur);

		mainPanel.add(globalPanel, gbc);

		// ==========================================
		// 3. 3270 PALETTE TUNER (The Fix)
		// ==========================================
		gbc.gridy++;
		JPanel palettePanel = new JPanel(new GridBagLayout());
		palettePanel.setBorder(BorderFactory.createTitledBorder("3270 Extended Palette (Host Colors)"));

		String[] colorNames = { "N/A", "Blue", "Red", "Pink", "Green", "Turquoise", "Yellow", "White" };

		// We iterate 1-7 because 3270 colors are 1-based indices in the palette array
		GridBagConstraints pGbc = new GridBagConstraints();
		pGbc.fill = GridBagConstraints.HORIZONTAL;
		pGbc.insets = new Insets(2, 2, 2, 2);
		pGbc.weightx = 1.0;

		Color[] currentPalette = screenModel.getPalette();

		for (int i = 1; i <= 7; i++) {
			final int colorIndex = i;
			pGbc.gridy = i - 1;

			// A. Color Name
			pGbc.gridx = 0;
			pGbc.weightx = 0.0;
			palettePanel.add(new JLabel(colorNames[i] + ":  "), pGbc);

			// B. Preview Label (Black Background to test contrast)
			pGbc.gridx = 1;
			pGbc.weightx = 1.0;
			JLabel preview = new JLabel(" THE QUICK BROWN FOX ", JLabel.CENTER);
			preview.setOpaque(true);
			preview.setBackground(Color.BLACK);
			preview.setForeground(currentPalette[i]);
			preview.setBorder(new LineBorder(Color.GRAY));
			palettePanel.add(preview, pGbc);

			// C. Change Button
			pGbc.gridx = 2;
			pGbc.weightx = 0.0;
			JButton changeBtn = new JButton("Edit...");
			changeBtn.setPreferredSize(new Dimension(70, 24));
			/*
			 * changeBtn.addActionListener(e -> { Color initial =
			 * screenModel.getPalette()[colorIndex]; Color newC =
			 * JColorChooser.showDialog(dialog, "Edit " + colorNames[colorIndex], initial);
			 * 
			 * if (newC != null) { // 1. Update Model screenModel.getPalette()[colorIndex] =
			 * newC;
			 * 
			 * // 2. Update Preview in Dialog preview.setForeground(newC);
			 * 
			 * // 3. Repaint Main Terminal immediately so user can see context
			 * terminalPanel.repaint(); } }); palettePanel.add(changeBtn, pGbc);
			 */
			changeBtn.addActionListener(e -> {
				Color initial = screenModel.getPalette()[colorIndex];

				// 1. Create a custom JColorChooser
				JColorChooser chooser = new JColorChooser(initial);

				// 2. Create a Custom Preview Panel (Text on Black)
				JPanel customPreview = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER));
				customPreview.setBackground(Color.BLACK);
				customPreview.setPreferredSize(new Dimension(300, 60));

				JLabel previewLabel = new JLabel("Sample Text in 3270 Mode");
				previewLabel.setForeground(initial);
				previewLabel.setFont(new Font("Monospaced", Font.BOLD, 16));

				customPreview.add(previewLabel);
				chooser.setPreviewPanel(customPreview);

				// 3. Update the preview text color dynamically as the user picks colors
				chooser.getSelectionModel().addChangeListener(evt -> {
					previewLabel.setForeground(chooser.getColor());
				});

				// 4. Create the Dialog wrapper
				// We use an ActionListener for the "OK" button
				java.awt.event.ActionListener okActionListener = evt -> {
					Color newC = chooser.getColor();
					if (newC != null) {
						// Update Model
						screenModel.getPalette()[colorIndex] = newC;
						// Update the Preview in the Main List (parent dialog)
						preview.setForeground(newC);
						// Repaint Terminal
						terminalPanel.repaint();
					}
				};

				JDialog colorDialog = JColorChooser.createDialog(dialog, "Edit " + colorNames[colorIndex], true, // modal
						chooser, okActionListener, null // cancel listener (default is close)
				);

				colorDialog.setVisible(true);
			});
			palettePanel.add(changeBtn, pGbc);
		}

		mainPanel.add(palettePanel, gbc);

		// Footer
		JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton close = new JButton("Close");
		close.addActionListener(e -> dialog.dispose());
		footer.add(close);

		dialog.add(scrollWrapper, BorderLayout.CENTER);
		dialog.add(footer, BorderLayout.SOUTH);

		dialog.pack();
		// Ensure it doesn't exceed screen height
		dialog.setSize(new Dimension(dialog.getWidth() + 20, Math.min(600, dialog.getHeight())));
		dialog.setLocationRelativeTo(getParentFrame());
		dialog.setVisible(true);
	}

	public void showColorSchemeDialogOld() {
		JDialog dialog = new JDialog(getParentFrame(), "Color Settings", true);
		dialog.setLayout(new BorderLayout());

		JPanel mainPanel = new JPanel(new GridBagLayout());
		mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(5, 5, 5, 5);

		// Presets
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.gridwidth = 2;
		mainPanel.add(new JLabel("Load Preset Scheme:"), gbc);

		gbc.gridy = 1;
		JComboBox<String> schemeBox = new JComboBox<>();
		schemeBox.addItem("Green on Black (Classic)");
		schemeBox.addItem("White on Black");
		schemeBox.addItem("Amber on Black");
		schemeBox.addItem("Green on Dark Green");
		schemeBox.addItem("IBM 3270 Blue");
		schemeBox.addItem("Solarized Dark");

		JButton applyPreset = new JButton("Apply");

		// --- FIX: Wrap logic in try-finally to ensure dialog closes ---
		applyPreset.addActionListener(e -> {
			try {
				applyColorScheme((String) schemeBox.getSelectedItem());
			} catch (Exception ex) {
				ex.printStackTrace();
			} finally {
				dialog.dispose();
			}
		});

		JPanel presetPanel = new JPanel(new BorderLayout(5, 0));
		presetPanel.add(schemeBox, BorderLayout.CENTER);
		presetPanel.add(applyPreset, BorderLayout.EAST);
		mainPanel.add(presetPanel, gbc);

		// RESTORED: Customize Section
		gbc.gridy = 2;
		mainPanel.add(new JSeparator(), gbc);
		gbc.gridy = 3;
		mainPanel.add(new JLabel("Customize Current Colors:"), gbc);

		gbc.gridy = 4;
		gbc.gridwidth = 1;
		JButton btnBg = new JButton("Background...");
		btnBg.addActionListener(e -> {
			Color newC = JColorChooser.showDialog(dialog, "Screen Background", screenModel.getScreenBackground());
			if (newC != null) {
				screenModel.setScreenBackground(newC);
				terminalPanel.setBackground(newC);
				if (scrollPane != null && scrollPane.getViewport() != null)
					scrollPane.getViewport().setBackground(newC);
				terminalPanel.repaint();
			}
		});
		mainPanel.add(btnBg, gbc);

		gbc.gridx = 1;
		JButton btnFg = new JButton("Default Text...");
		btnFg.addActionListener(e -> {
			Color newC = JColorChooser.showDialog(dialog, "Default Text", screenModel.getDefaultForeground());
			if (newC != null) {
				screenModel.setDefaultForeground(newC);
				terminalPanel.setForeground(newC);
				terminalPanel.repaint();
			}
		});
		mainPanel.add(btnFg, gbc);

		gbc.gridx = 0;
		gbc.gridy = 5;
		JButton btnCur = new JButton("Cursor Color...");
		btnCur.addActionListener(e -> {
			Color newC = JColorChooser.showDialog(dialog, "Cursor Color", screenModel.getCursorColor());
			if (newC != null) {
				screenModel.setCursorColor(newC);
				terminalPanel.repaint();
			}
		});
		mainPanel.add(btnCur, gbc);

		dialog.add(mainPanel, BorderLayout.CENTER);

		JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton close = new JButton("Close");
		close.addActionListener(e -> dialog.dispose());
		footer.add(close);
		dialog.add(footer, BorderLayout.SOUTH);

		dialog.pack();
		dialog.setLocationRelativeTo(getParentFrame());
		dialog.setVisible(true);
	}

	public void showKeyboardMappingDialog() {
		new KeyboardSettingsDialog(getParentFrame(), this).setVisible(true);
	}

	public void showTerminalSettingsDialog() {
		JDialog dialog = new JDialog(getParentFrame(), "Terminal Settings", true);
		dialog.setLayout(new BorderLayout());
		JPanel p = new JPanel(new GridLayout(0, 2, 10, 10));
		p.setBorder(new EmptyBorder(10, 10, 10, 10));
		p.add(new JLabel("Cursor Style:"));
		JComboBox<String> cursorBox = new JComboBox<>(new String[] { "Block", "Underscore", "I-Beam" });
		p.add(cursorBox);
		JCheckBox blink = new JCheckBox("Cursor Blink", true);
		JCheckBox sound = new JCheckBox("Sound", enableSound);

		// NEW CHECKBOX
		JCheckBox crosshair = new JCheckBox("Crosshair", terminalPanel.isShowCrosshair());

		p.add(blink);
		p.add(sound);
		p.add(crosshair); // Add to panel

		JButton ok = new JButton("OK");
		ok.addActionListener(e -> {
			String style = (String) cursorBox.getSelectedItem();
			if (style.equals("Block"))
				terminalPanel.setCursorStyle(TerminalPanel.CursorStyle.BLOCK);
			else if (style.equals("Underscore"))
				terminalPanel.setCursorStyle(TerminalPanel.CursorStyle.UNDERSCORE);
			else
				terminalPanel.setCursorStyle(TerminalPanel.CursorStyle.I_BEAM);
			this.enableSound = sound.isSelected();

			// APPLY CROSSHAIR
			terminalPanel.setShowCrosshair(crosshair.isSelected());

			// Update the optimization flag
			terminalPanel.setCursorBlinkEnabled(blink.isSelected());

			dialog.dispose();
		});
		dialog.add(p, BorderLayout.CENTER);
		dialog.add(ok, BorderLayout.SOUTH);
		dialog.pack();
		dialog.setLocationRelativeTo(getParentFrame());
		dialog.setVisible(true);
	}

	public int getFontSize() {
		return terminalPanel.getTerminalFont().getSize();
	}

	public void setFontSize(int size) {
		if (terminalPanel == null)
			return;
		// Re-use logic to ensure safety
		changeFontSize(size - terminalPanel.getTerminalFont().getSize());
	}

	public void setFontSizeNoResize(int size) {
		if (terminalPanel == null)
			return;
		// Update the font and status, but DO NOT call snapWindow()
		// We let the parent Emulator handle the packing/resizing.
		terminalPanel.setFont(new Font("Monospaced", Font.PLAIN, size));
		statusBar.setStatus("Font size set to " + size + "pt");
	}

	public void setCursorStyle(CursorStyle style) {
		terminalPanel.setCursorStyle(style == CursorStyle.BLOCK ? TerminalPanel.CursorStyle.BLOCK
				: style == CursorStyle.UNDERSCORE ? TerminalPanel.CursorStyle.UNDERSCORE
						: TerminalPanel.CursorStyle.I_BEAM);
	}

	public void showAIChatDialog(Frame owner, String text) {
		AIManager.getInstance().showChatDialog(owner, text);
	}

	/**
	 * Uploads a String (e.g., AI Code Block) directly to a Host Dataset.
	 * 
	 * FIX: 1. Prioritizes HostType.LINUX if the filename looks like a path. 2.
	 * Passes the callback into 'uploadTextToLinuxConsole' so the Success dialog
	 * waits for the thread to actually finish.
	 */
	public void uploadTextToHost(String textContent, String hostDataset, HostType ignoredType,
			MemoryTransferCallback callback) {
		// 1. Intelligent Detection
		HostType inferred = inferHostType(hostDataset);

		// Trust the filename over the dropdown if it looks like Linux
		if (inferred == HostType.LINUX) {
			this.hostType = HostType.LINUX;
		} else if (ignoredType == null) {
			this.hostType = inferred;
		} else {
			this.hostType = ignoredType;
		}

		this.isMemoryTransfer = true;
		this.ftDirection = FileTransferDirection.UPLOAD; // <--- FIX: Explicitly set direction
		this.transferCallback = callback;
		this.memoryUploadData = textContent.getBytes(StandardCharsets.UTF_8);

		// BRANCH: LINUX CONSOLE PASTE
		if (this.hostType == HostType.LINUX) {
			// Pass raw bytes and the callback to the thread
			uploadTextToLinuxConsole(this.memoryUploadData, hostDataset, callback);
			return;
		}

		// BRANCH: MAINFRAME IND$FILE
		this.currentFilename = "AI_Generated_Content";

		// Smart LRECL Calculation
		int maxLineLen = 80;
		if (textContent != null) {
			String[] lines = textContent.split("\\r?\\n");
			for (String line : lines) {
				if (line.length() > maxLineLen)
					maxLineLen = line.length();
			}
		}
		int lrecl = Math.max(255, maxLineLen);

		String cmd = buildIndFileCommand(false, this.hostType == HostType.TSO, hostDataset, true, true, false, "V",
				String.valueOf(lrecl), "", "");

		showProgressDialog("Uploading to Host (" + this.hostType + ")...", memoryUploadData.length);
		sendTransferCommand(cmd);
	}

	/**
	 * Downloads text from Linux via Screen Scraping (Corrected).
	 * 
	 * FIXES: 1. BACKWARD SCAN LIMIT: Explicitly stops scanning at the PREVIOUS
	 * marker or the script invocation command. This prevents reading duplicate data
	 * from previous chunks (the primary cause of Base64 decode errors). 2. GARBAGE
	 * FILTER: Filters out "ACK" responses and short lines (<4 chars) to avoid
	 * corrupting the Base64 buffer. 3. DYNAMIC BATCHING: Uses smart clearing to
	 * optimize speed.
	 */

	public void downloadTextFromHost(String hostDataset, HostType ignoredType, MemoryTransferCallback callback) {
		// 1. Intelligent Detection
		HostType inferred = inferHostType(hostDataset);

		// If it looks like Linux, trust the filename over the dropdown
		if (inferred == HostType.LINUX) {
			this.hostType = HostType.LINUX;
		} else if (ignoredType == null) {
			this.hostType = inferred;
		} else {
			this.hostType = ignoredType;
		}

		// BRANCH: LINUX CONSOLE SCRAPE
		if (this.hostType == HostType.LINUX) {
			downloadTextFromLinuxConsole(hostDataset, callback);
			return;
		}

		// BRANCH: MAINFRAME IND$FILE
		this.isMemoryTransfer = true;
		this.ftDirection = FileTransferDirection.DOWNLOAD; // <--- FIX: Explicitly set direction
		this.transferCallback = callback;
		this.memoryDownloadBuffer = new ByteArrayOutputStream();

		// --- AUTO-DETECT LOGIC ---
		this.hostType = inferHostType(hostDataset);

		this.currentFilename = hostDataset;

		// Build command using the DETECTED type
		String cmd = buildIndFileCommand(true, this.hostType == HostType.TSO, hostDataset, true, true, false, "", "",
				"", "");

		showProgressDialog("Downloading from Host (" + this.hostType + ")...", 0);
		sendTransferCommand(cmd);
	}

	// Refactored helper to send the command string (extracted from
	// initiateFileTransfer)
	private void sendTransferCommand(String command) {
		try {
			// ... (Same logic as initiateFileTransfer: clear field, type command, enter)
			// ...
			int homePos = -1, size = screenModel.getSize();
			for (int i = 0; i < size; i++) {
				if (screenModel.isFieldStart(i) && (screenModel.getAttr(i) & 0x20) == 0) {
					homePos = i + 1;
					break;
				}
			}
			if (homePos != -1)
				screenModel.setCursorPos(homePos % size);
			else
				tabToNextField();

			eraseToEndOfField();

			int cPos = screenModel.getCursorPos();
			for (char c : command.toCharArray()) {
				if (!screenModel.isProtected(cPos)) {
					screenModel.setChar(cPos, c);
					screenModel.setModified(cPos);
					cPos = (cPos + 1) % size;
					screenModel.setCursorPos(cPos);
				}
			}
			terminalPanel.repaint();
			sendAID(AID_ENTER);
		} catch (Exception e) {
			if (transferCallback != null)
				transferCallback.onError(e.getMessage());
		}
	}

	public static HostType inferHostType(String filename) {
		if (filename == null)
			return HostType.TSO; // Default safety

		String clean = filename.trim();

		// Rule 0: Linux Indicators
		// - Contains '/' (Absolute path or relative path like 'dir/file')
		// - Starts with './' (Explicit relative path)
		// - Starts with '.' followed by letters (Hidden file like '.bashrc', distinct
		// from TSO '.qualifier')
		if (clean.contains("/") || clean.startsWith("./")
				|| (clean.startsWith(".") && !clean.contains("..") && !clean.toUpperCase().equals(clean))) {
			// The case check !clean.toUpperCase().equals(clean) is a weak heuristic
			// implying if it has lowercase, it's likely Linux, but '/' is the strong
			// signal.
			return HostType.LINUX;
		}

		// Rule 1: CMS uses spaces to separate FN FT FM (e.g., "PROFILE EXEC A")
		// TSO datasets typically do not contain spaces (unless enclosed in quotes,
		// which is rare for IND$FILE input)
		if (clean.contains(" ")) {
			return HostType.CMS;
		}

		// Rule 2: TSO often uses parentheses for PDS members (e.g., "MY.LIB(MEMBER)")
		if (clean.contains("(") && clean.contains(")")) {
			return HostType.TSO;
		}

		// Rule 3: TSO uses dots for qualifiers (e.g., "A.B.C").
		// CMS *can* use dots in filenames, but usually they are accompanied by spaces
		// for the filetype.
		// If it's just "A.B.C" with no spaces, it's almost certainly TSO.
		if (clean.contains(".")) {
			return HostType.TSO;
		}

		// Fallback: Single word (e.g. "MYFILE").
		// On TSO, this implies "userid.MYFILE".
		// On CMS, a single word is usually invalid for IND$FILE (needs Filetype).
		// Therefore, TSO is the safer default.
		return HostType.TSO;
	}

	private boolean isStatusNotAccepted() {
		// CP Status is usually in the last 20-30 characters of the screen
		int size = screenModel.getSize();
		int checkLen = 40;
		int start = Math.max(0, size - checkLen);

		String bottomText = screenModel.getString(start, checkLen);
		return bottomText.contains("NOT ACCEPTED");
	}

	/**
	 * Uploads data to Linux via Base64 + ACK Flow Control.
	 * 
	 * FIXES: 1. URL-SAFE BASE64: Uses '-' and '_' instead of '+' and '/' to avoid
	 * EBCDIC translation issues that corrupt binary streams. 2. DECODE PIPELINE:
	 * Uses 'tr' to restore standard Base64 before decoding. 3. COMPATIBILITY:
	 * Removed '-i' flag from base64 command (incompatible with BusyBox).
	 */
	private void uploadTextToLinuxConsole(byte[] content, String filename, MemoryTransferCallback callback) {
		if (content == null || content.length == 0) {
			if (callback != null)
				callback.onError("No content to upload.");
			return;
		}

		String safeName = filename.trim().replaceAll("[^a-zA-Z0-9./_-]", "_");
		String tempFile = safeName + ".b64";
		String delimiter = "EOF" + java.util.UUID.randomUUID().toString().substring(0, 5).toUpperCase();

		// USE URL ENCODER (Safe for EBCDIC/ASCII transit)
		// Replaces '+' with '-' and '/' with '_'
		String b64 = java.util.Base64.getUrlEncoder().encodeToString(content);

		List<String> chunks = new ArrayList<>();
		int chunkLen = 76;
		for (int i = 0; i < b64.length(); i += chunkLen) {
			chunks.add(b64.substring(i, Math.min(b64.length(), i + chunkLen)));
		}

		new Thread(() -> {
			SwingUtilities.invokeLater(() -> terminalPanel.setPaintingEnabled(false));
			try {
				// 1. PRE-CLEAR & CONFIG
				SwingUtilities.invokeLater(() -> statusBar.setStatus("Linux Upload: Initializing..."));
				sendAID(AID_CLEAR);
				Thread.sleep(250);

				sendSafely("stty -echo", AID_ENTER);
				Thread.sleep(250);

				// 2. DEFINE RECEIVER FUNCTION
				// Uses printf to ensure strict newline handling
				String part1 = "rx(){ echo 'RDY';i=0;while read -r l;do";
				String part2 = "if [ \"$l\" = \"$2\" ];then break;fi;printf \"%s\\n\" \"$l\">>\"$1\";";
				String part3 = "i=$((i+1));echo \"ACK$i\";done;}";

				sendSafely(part1, AID_ENTER);
				sendSafely(part2, AID_ENTER);
				sendSafely(part3, AID_ENTER);
				Thread.sleep(500);

				// 3. START RECEIVER
				sendSafely("", AID_CLEAR);
				Thread.sleep(250);
				sendSafely("rx " + tempFile + " " + delimiter, AID_ENTER);

				if (!waitForString("RDY", 5000)) {
					throw new IOException("Handshake failed: Host did not reply with RDY.");
				}

				sendSafely("", AID_CLEAR);
				Thread.sleep(100);

				// 4. SEND LOOP
				int total = chunks.size();
				// Use 10-line batches to account for prompts/status lines
				int batchSize = 10;

				for (int i = 0; i < total; i++) {
					String chunk = chunks.get(i);
					int seq = i + 1;

					SwingUtilities.invokeLater(
							() -> statusBar.setStatus(String.format("Linux Upload: Chunk %d of %d", seq, total)));

					sendText(chunk);
					sendAID(AID_ENTER);

					String expectedAck = "ACK" + seq;
					if (!waitForString(expectedAck, 3000)) {
						sendAID(AID_CLEAR);
						if (!waitForString(expectedAck, 2000)) {
							throw new IOException("Timeout waiting for " + expectedAck);
						}
					}

					if (seq % batchSize == 0) {
						sendAID(AID_CLEAR);
						Thread.sleep(50);
					}
				}

				// 5. FINISH
				SwingUtilities.invokeLater(() -> statusBar.setStatus("Linux Upload: Finalizing..."));
				sendText(delimiter);
				sendAID(AID_ENTER);
				Thread.sleep(500);

				// 6. DECODE & CLEANUP
				// Pipeline: Cat -> Translate URL-Safe back to Std -> Base64 Decode
				String decodeCmd = "cat " + tempFile + " | tr '_-' '/+' | base64 -d > " + safeName;
				sendSafely(decodeCmd, AID_ENTER);
				Thread.sleep(500);

				sendSafely("rm " + tempFile, AID_ENTER);
				Thread.sleep(200);

				sendSafely("unset -f rx", AID_ENTER);
				sendSafely("", AID_CLEAR);

				SwingUtilities.invokeLater(() -> statusBar.setStatus("Linux Upload: Complete"));

				if (callback != null)
					callback.onUploadComplete();

			} catch (Exception e) {
				e.printStackTrace();
				SwingUtilities.invokeLater(() -> statusBar.setStatus("Linux Upload: Error"));
				if (callback != null)
					callback.onError(e.getMessage());
			} finally {
				try {
					sendSafely("stty echo", AID_ENTER);
					sendSafely("", AID_CLEAR);
				} catch (Exception ex) {
				}

				SwingUtilities.invokeLater(() -> {
					terminalPanel.setPaintingEnabled(true);
					terminalPanel.repaint();
				});
			}
		}).start();
	}

	/**
	 * Downloads text from Linux via Screen Scraping (Robust).
	 * 
	 * FIXES: 1. FILTERING: Ignores "ACK" and short lines (<4 chars) to prevent
	 * stream corruption. 2. NORMALIZATION: Scrapes both standard and URL-safe
	 * Base64 chars, then normalizes to standard Base64 before decoding. This
	 * handles cases where 'tr' might fail on the host. 3. FLOW CONTROL: Uses "ACK"
	 * + Enter for robust input handling.
	 */
	private void downloadTextFromLinuxConsole(String filename, MemoryTransferCallback callback) {
		new Thread(() -> {
			SwingUtilities.invokeLater(() -> terminalPanel.setPaintingEnabled(false));
			try {
				String safeName = filename.trim();
				String id = java.util.UUID.randomUUID().toString().substring(0, 5);
				String tempFile = "dl_" + id + ".tmp";
				String splitPrefix = "chk_" + id + "_";
				String scriptName = "run_" + id + ".sh";
				StringBuilder base64Buffer = new StringBuilder();

				final int CHUNK_SIZE = 10;

				// 1. Initial Setup
				SwingUtilities.invokeLater(() -> statusBar.setStatus("Linux Download: Initializing..."));
				sendAID(AID_CLEAR);
				Thread.sleep(500);

				// Prepare Source: Encode -> Translate to URL-Safe (Robust Syntax) -> Save
				String prepCmd = "base64 -w 76 " + safeName + " | tr '/+' '_-' > " + tempFile;
				sendSafely(prepCmd, AID_ENTER);
				Thread.sleep(250);

				sendSafely("split -l " + CHUNK_SIZE + " " + tempFile + " " + splitPrefix, AID_ENTER);
				Thread.sleep(250);

				List<String> scriptLines = new ArrayList<>();
				scriptLines.add("i=0");
				scriptLines.add("for f in " + splitPrefix + "*; do");
				scriptLines.add("  cat $f");
				scriptLines.add("  echo \"---WAIT $i---\"");
				scriptLines.add("  read -r _");
				scriptLines.add("  rm $f");
				scriptLines.add("  i=$((i+1))");
				scriptLines.add("done");
				scriptLines.add("rm " + tempFile);
				scriptLines.add("echo \"---EOF---\"");
				scriptLines.add("rm " + scriptName);

				sendSafely("echo '" + scriptLines.get(0) + "' > " + scriptName, AID_ENTER);
				Thread.sleep(100);
				for (int j = 1; j < scriptLines.size(); j++) {
					sendSafely("echo '" + scriptLines.get(j) + "' >> " + scriptName, AID_ENTER);
					Thread.sleep(50);
				}

				sendAID(AID_CLEAR);
				Thread.sleep(500);
				sendSafely("sh " + scriptName, AID_ENTER);

				// 2. Scrape Loop
				boolean downloading = true;
				int chunkIndex = 0;

				while (downloading) {
					String currentMarker = "---WAIT " + chunkIndex + "---";

					final int cIdx = chunkIndex + 1;
					final int bytes = base64Buffer.length();
					SwingUtilities.invokeLater(() -> statusBar
							.setStatus(String.format("Linux Download: Chunk %d (%d chars)...", cIdx, bytes)));

					String state = waitForSmartMarker(currentMarker, "---EOF---", 5000);

					if (state == null) {
						sendAID(AID_CLEAR);
						state = waitForSmartMarker(currentMarker, "---EOF---", 5000);
						if (state == null)
							throw new IOException("Timeout waiting for " + currentMarker);
					}

					if (state.equals(currentMarker)) {
						int rows = screenModel.getRows();
						int cols = screenModel.getCols();
						int markerRow = -1;

						for (int r = 0; r < rows; r++) {
							String line = screenModel.getString(r * cols, cols);
							if (line.contains(currentMarker)) {
								markerRow = r;
								break;
							}
						}

						if (markerRow != -1) {
							List<String> validLines = new ArrayList<>();
							int linesScanned = 0;

							for (int r = markerRow - 1; r >= 0 && linesScanned < CHUNK_SIZE; r--) {
								String line = screenModel.getString(r * cols, cols).trim();
								linesScanned++;

								// FILTER: Ignore ACK echo and short garbage
								if (line.equals("ACK"))
									continue;
								if (line.length() < 4)
									continue;

								// REGEX: Permissive match (Standard OR URL-Safe)
								if (line.matches("^[A-Za-z0-9+/\\-_=]+$")) {
									validLines.add(0, line);
								}
							}
							for (String l : validLines)
								base64Buffer.append(l);
						}

						// --- Advance ---
						sendAID(AID_CLEAR);
						Thread.sleep(250);
						sendSafely("ACK", AID_ENTER);

						chunkIndex++;
					} else {
						downloading = false;
					}
				}

				sendSafely("", AID_CLEAR);
				SwingUtilities.invokeLater(() -> statusBar.setStatus("Linux Download: Complete"));

				try {
					// NORMALIZE: Ensure we have standard Base64 before decoding
					// Replaces URL-safe chars (-_) with Standard (+/)
					String standardB64 = base64Buffer.toString().replace('-', '+').replace('_', '/');

					byte[] decoded = java.util.Base64.getDecoder().decode(standardB64);

					if (callback != null)
						callback.onDownloadComplete(decoded);
				} catch (IllegalArgumentException e) {
					if (callback != null)
						callback.onError("Base64 Decode: " + e.getMessage());
				}

			} catch (Exception e) {
				SwingUtilities.invokeLater(() -> statusBar.setStatus("Linux Download: Error"));
				if (callback != null)
					callback.onError(e.getMessage());
			} finally {
				SwingUtilities.invokeLater(() -> {
					terminalPanel.setPaintingEnabled(true);
					terminalPanel.repaint();
				});
			}
		}).start();
	}

	/**
	 * Types a string into the emulator as if the user typed it. Handles basic ASCII
	 * mapping.
	 */
	private void sendText(String text) {
		if (text == null)
			return;
		for (char c : text.toCharArray()) {
			int p = screenModel.getCursorPos();
			if (!screenModel.isProtected(p)) {
				screenModel.setChar(p, c);
				screenModel.setModified(p);
				// Move cursor
				int cols = screenModel.getCols();
				int next = (p + 1) % screenModel.getSize();

				// Handle wrap (simple) or field skip?
				// For a paste/type operation, simple cursor move is usually enough
				// unless we hit a protected field.
				if (screenModel.isProtected(next)) {
					// Try to find next unprotected field (Auto-Skip behavior)
					next = screenModel.findNextField(next);
					// If next field starts at 'next', we need to move 1 past the attribute byte
					if (screenModel.isFieldStart(next)) {
						next = (next + 1) % screenModel.getSize();
					}
				}
				screenModel.setCursorPos(next);
			} else {
				// Tried to type in protected field. Skip or Stop?
				// For a "Paste" operation, skipping to the next field is usually friendlier.
				tabToNextField();
				// Retry the character? Or just drop it?
				// Usually dropping it is safer than desynchronizing the stream.
			}
		}
		// Do NOT call repaint() here for performance if we are in a loop;
		// let the caller handle repaints or the timer will pick it up.
	}

	/**
	 * Robust sender that handles the z/VM "NOT ACCEPTED" penalty box.
	 */
	/**
	 * Robust sender that handles the z/VM "NOT ACCEPTED" penalty box. Returns true
	 * if successful, false if retries exhausted.
	 */
	private boolean sendSafely(String text, int aid) throws InterruptedException {
		int retries = 0;
		// Increased retries to 10 to handle heavy load/slow guests
		while (retries < 10) {

			// 1. PRE-CHECK: Am I already in the penalty box?
			// If we try to type while "NOT ACCEPTED" is on screen, it will just fail again.
			if (isStatusNotAccepted()) {
				// System.out.println("Waiting for penalty box to clear...");
				waitForStatusClear();
				// Add a tiny breather after it clears to let CP buffers settle
				Thread.sleep(100);
			}

			// 2. SEND: Type and Hit Enter
			if (text != null && !text.isEmpty()) {
				sendText(text);
			}
			sendAID(aid);

			// 3. WAIT: Wait for Host Response (Unlock/Update)
			synchronized (keyboardLockMonitor) {
				keyboardLockMonitor.wait(5000);
			}

			// 4. POST-CHECK: Did the host reject it?
			if (isStatusNotAccepted()) {
				// The input we just sent was discarded.
				// We must loop back and RE-SEND the text.
				retries++;

				// Wait for the message to clear before the next loop iteration
				waitForStatusClear();
				Thread.sleep(200); // Extra safety buffer after a rejection
			} else {
				// Success!
				return true;
			}
		}

		// System.err.println("Failed to send text after " + retries + " retries.");
		logger.severe("Failed to send text after " + retries + " retries.");
		return false;
	}

	/**
	 * Blocks until the "NOT ACCEPTED" status disappears from the screen or a
	 * timeout occurs.
	 */
	private void waitForStatusClear() {
		long endTime = System.currentTimeMillis() + 5000; // 5s max wait
		while (isStatusNotAccepted() && System.currentTimeMillis() < endTime) {
			try {
				synchronized (keyboardLockMonitor) {
					// Wait for the next screen update from the host
					keyboardLockMonitor.wait(500);
				}
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				break;
			}
		}
	}

	private boolean waitForString(String expected, int timeoutMs) {
		long deadline = System.currentTimeMillis() + timeoutMs;
		while (System.currentTimeMillis() < deadline) {
			String content = screenModel.getString(0, screenModel.getSize());
			if (content.contains(expected))
				return true;
			synchronized (keyboardLockMonitor) {
				try {
					keyboardLockMonitor.wait(200);
				} catch (InterruptedException e) {
					return false;
				}
			}
		}
		return false;
	}

	// NEW Helper: Wait for one of multiple strings, return the one found
	private String waitForAnyString(String[] expected, int timeoutMs) {
		long deadline = System.currentTimeMillis() + timeoutMs;
		while (System.currentTimeMillis() < deadline) {
			String content = screenModel.getString(0, screenModel.getSize());
			for (String s : expected) {
				if (content.contains(s))
					return s;
			}
			synchronized (keyboardLockMonitor) {
				try {
					keyboardLockMonitor.wait(200);
				} catch (InterruptedException e) {
					return null;
				}
			}
		}
		return null;
	}

	/**
	 * Scans the screen for markers, IGNORING lines that contain 'echo'. This
	 * prevents false detection from command history.
	 */
	private String waitForSmartMarker(String waitMarker, String eofMarker, int timeoutMs) {
		long deadline = System.currentTimeMillis() + timeoutMs;
		while (System.currentTimeMillis() < deadline) {
			int rows = screenModel.getRows();
			int cols = screenModel.getCols();

			for (int r = 0; r < rows; r++) {
				String line = screenModel.getString(r * cols, cols);

				// CRITICAL FILTER: Ignore command history lines
				if (line.contains("echo") || line.contains(">>"))
					continue;

				if (line.contains(waitMarker))
					return waitMarker;
				if (line.contains(eofMarker))
					return eofMarker;
			}

			synchronized (keyboardLockMonitor) {
				try {
					keyboardLockMonitor.wait(200);
				} catch (InterruptedException e) {
					return null;
				}
			}
		}
		return null;
	}
}
