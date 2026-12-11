import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.canvas.*;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.animation.*;
import javafx.util.Duration;
import managers.*;
import java.util.Random;

public class CrimeSystemGUI extends Application {

    // ── Amber/Sepia Investigation Palette ────────────────────────────
    private static final String BG_VOID   = "#0d0b08", BG_DARK  = "#13100c";
    private static final String BG_CARD   = "#1a1510", BG_INPUT = "#100e0a";
    private static final String AMBER     = "#c8860a", AMBER_BR = "#e8a020";
    private static final String SEPIA     = "#8b6914", SEPIA_LT = "#d4aa50";
    private static final String BLOOD_RED = "#8b1a1a", BLOOD_BR = "#cc2222";
    private static final String PAPER     = "#c8b878", PAPER_DK = "#8a7040";
    private static final String NEON_GRN  = "#44cc66", CYAN     = "#20b8cc";
    private static final String TEXT_PRI  = "#e0d4b0", TEXT_DIM = "#6a5c38";
    private static final String CORK      = "#7a5c2a", CORK_LT  = "#a07838";

    private static final String[][] USERS = {{"admin","admin123","Administrator"},{"detective","det456","Det. Smith"}};
    private String currentUser = "Agent";

    private structures.LinkedList detectiveLog = new structures.LinkedList();
    private structures.Stack      undoStack    = new structures.Stack();
    private RecordManager         rm;
    private InvestigationManager  im;
    private CaseManager           cm;
    private EvidenceManager       em;
    private LogManager            lm;

    private TextArea  outputArea;
    private Label     statusLabel;
    private Stage     primaryStage;
    private TabPane   mainTabs;
    private Label     statSuspects, statCrimes, statEvidence, statOpenCases;
    private HBox      suspectRow, evidenceRow;
    private FlowPane  caseFilesPane;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        rm = new RecordManager(undoStack, detectiveLog);
        im = new InvestigationManager(rm, undoStack, detectiveLog);
        cm = new CaseManager(rm, detectiveLog);
        em = new EvidenceManager(rm, detectiveLog);
        lm = new LogManager(detectiveLog, undoStack);
        stage.setTitle("⚖  CRIME INVESTIGATION SYSTEM  ─  CLASSIFIED");
        stage.setMinWidth(980); stage.setMinHeight(700);
        stage.setScene(buildLoginScene());
        stage.show();
    }

    // ══════════════════════════════════════════════════════════════════
    //  LOGIN SCENE  — full crime scene canvas art
    // ══════════════════════════════════════════════════════════════════
    private Scene buildLoginScene() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color:#080604;");
        Canvas bg = new Canvas(980, 700);
        drawCrimeSceneBG(bg);
        VBox card = buildLoginCard();
        StackPane.setAlignment(card, Pos.CENTER);
        root.getChildren().addAll(bg, card);
        return new Scene(root, 980, 700);
    }

    /** Full crime-scene background: floor, chalk outline, blood splatters,
     *  fingerprint, bullet holes, evidence markers, tape, corkboard */
    private void drawCrimeSceneBG(Canvas c) {
        GraphicsContext gc = c.getGraphicsContext2D();
        Random r = new Random(42);

        // ── 1. DARK CONCRETE FLOOR ──────────────────────────────────
        gc.setFill(Color.web("#0c0a08")); gc.fillRect(0,0,980,700);
        // Concrete cracks / texture lines
        gc.setLineWidth(0.4);
        for (int i=0;i<40;i++){
            double x1=r.nextDouble()*980, y1=r.nextDouble()*700;
            double x2=x1+(r.nextDouble()-0.5)*120, y2=y1+(r.nextDouble()-0.5)*80;
            gc.setStroke(Color.web("#1e1a14", 0.5+r.nextDouble()*0.4));
            gc.strokeLine(x1,y1,x2,y2);
        }
        // Floor tiles
        gc.setStroke(Color.web("#181410",0.6)); gc.setLineWidth(0.5);
        for(int x=0;x<980;x+=80) gc.strokeLine(x,0,x,700);
        for(int y=0;y<700;y+=80) gc.strokeLine(0,y,980,y);

        // ── 2. LARGE FINGERPRINT — centre-right (magnifying glass style) ──
        drawBigFingerprint(gc, 720, 340, 200);

        // ── 3. CHALK BODY OUTLINE — lying on floor (left-centre area) ────
        drawChalkBodyOutline(gc, 160, 380);

        // ── 4. BLOOD SPLATTERS ─────────────────────────────────────────
        // Large main splatter top-left
        drawBloodSplatter(gc, r, 80,  110, 90,  0.82);
        // Medium splatter near body
        drawBloodSplatter(gc, r, 260, 440, 55,  0.75);
        // Small drips/trail
        drawBloodSplatter(gc, r, 180, 320, 30,  0.65);
        drawBloodSplatter(gc, r, 310, 280, 22,  0.60);
        drawBloodSplatter(gc, r, 420, 500, 18,  0.55);
        drawBloodSplatter(gc, r, 550, 130, 40,  0.70);
        // Blood drip trail from body heading right
        drawBloodDripTrail(gc, r, 240, 410, 460, 430);

        // ── 5. EVIDENCE MARKERS (yellow A-frame cards) ─────────────────
        drawEvidenceMarker(gc,  95, 175, "1");
        drawEvidenceMarker(gc, 265, 495, "2");
        drawEvidenceMarker(gc, 420, 475, "3");
        drawEvidenceMarker(gc, 565, 160, "4");
        drawEvidenceMarker(gc, 720, 210, "5");

        // ── 6. BULLET HOLES ────────────────────────────────────────────
        drawBulletHole(gc, 650, 80);
        drawBulletHole(gc, 690, 95);
        drawBulletHole(gc, 860, 420);

        // ── 7. CRIME SCENE TAPE (two strips) ────────────────────────────
        drawCrimeSceneTape(gc, -10, 580, 580, 615);
        drawCrimeSceneTape(gc, 600, 40,  980, 80);

        // ── 8. CORKBOARD (right side, behind login card area) ────────────
        drawCorkboard(gc, r, 440, 100, 510, 480);

        // ── 9. SCANLINES + VIGNETTE ────────────────────────────────────
        gc.setFill(Color.web("#000000",0.025));
        for(int y=0;y<700;y+=2) gc.fillRect(0,y,980,1);
        RadialGradient vig = new RadialGradient(0,0,0.5,0.5,0.85,true,CycleMethod.NO_CYCLE,
                new Stop(0,Color.TRANSPARENT), new Stop(1,Color.web("#000000",0.80)));
        gc.setFill(vig); gc.fillRect(0,0,980,700);

        // ── 10. FOOTER STAMP ────────────────────────────────────────────
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 9));
        gc.setFill(Color.web(TEXT_DIM,0.22));
        gc.fillText("CASE FILE: CIS-2025-0042  ///  CLASSIFIED  ///  RESTRICTED ACCESS  ///  LAW ENFORCEMENT ONLY", 20, 693);
    }

    /** Large single fingerprint with dense ridge arcs, glowing amber tint */
    private void drawBigFingerprint(GraphicsContext gc, double cx, double cy, double size) {
        // Outer glow
        for(int g=5;g>=1;g--){
            gc.setStroke(Color.web(AMBER, 0.015*g));
            gc.setLineWidth(g*4);
            gc.strokeOval(cx-size*0.9,cy-size*1.1,size*1.8,size*2.2);
        }
        // Ridge arcs — concentric loops narrowing toward core
        for(int ring=4; ring<=52; ring+=2){
            double scaleX = size/52.0 * ring * 0.95;
            double scaleY = size/52.0 * ring * 1.15;
            double alpha  = ring < 20 ? 0.20 : ring < 36 ? 0.14 : 0.09;
            // Vary line weight for realism
            gc.setLineWidth(ring < 18 ? 1.1 : 0.7);
            gc.setStroke(Color.web(PAPER, alpha));
            // Core: tighter loops (arcs, not full ovals)
            if(ring < 22){
                gc.strokeArc(cx-scaleX, cy-scaleY, scaleX*2, scaleY*2, 20, 140, javafx.scene.shape.ArcType.OPEN);
            } else {
                gc.strokeOval(cx-scaleX, cy-scaleY, scaleX*2, scaleY*2);
            }
        }
        // Delta triangle (bifurcation point)
        gc.setStroke(Color.web(AMBER, 0.25)); gc.setLineWidth(1.0);
        gc.strokeLine(cx-12, cy+size*0.35, cx, cy+size*0.50);
        gc.strokeLine(cx,    cy+size*0.50, cx+12, cy+size*0.35);
        // Core dot
        gc.setFill(Color.web(AMBER, 0.35)); gc.fillOval(cx-4,cy-4,8,8);
        // Magnifying glass circle
        gc.setStroke(Color.web(AMBER, 0.30)); gc.setLineWidth(2.5);
        gc.strokeOval(cx-size*1.05, cy-size*1.2, size*2.1, size*2.4);
        // Magnifying handle
        gc.setLineWidth(4); gc.setStroke(Color.web(SEPIA, 0.40));
        gc.strokeLine(cx+size*0.78, cy+size*0.90, cx+size*1.18, cy+size*1.30);
        // Lens glare
        gc.setFill(Color.web("#ffffff",0.04));
        gc.fillOval(cx-size*0.70,cy-size*0.95,size*0.55,size*0.35);
        // Label
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 9));
        gc.setFill(Color.web(AMBER,0.35));
        gc.fillText("RIGHT MIDDLE", cx-size*0.9, cy-size*1.35);
        gc.fillText("LEFT MIDDLE",  cx+size*0.30, cy+size*1.45);
    }

    /** Chalk body outline — person lying on back */
    private void drawChalkBodyOutline(GraphicsContext gc, double cx, double cy) {
        gc.setStroke(Color.web("#e8e0c8", 0.55)); gc.setLineWidth(2.0);
        gc.setLineDashes(6,4);
        // Torso — large oval
        gc.strokeOval(cx-55, cy-30, 110, 70);
        // Head circle
        gc.strokeOval(cx-18, cy-75, 36, 38);
        // Left arm
        gc.strokeLine(cx-55,cy-10, cx-95,cy+35);
        gc.strokeLine(cx-95,cy+35, cx-88,cy+70);
        // Right arm
        gc.strokeLine(cx+55,cy-10, cx+90,cy+40);
        gc.strokeLine(cx+90,cy+40, cx+80,cy+72);
        // Left leg
        gc.strokeLine(cx-30,cy+40, cx-35,cy+100);
        gc.strokeLine(cx-35,cy+100, cx-20,cy+128);
        // Right leg
        gc.strokeLine(cx+30,cy+40, cx+38,cy+102);
        gc.strokeLine(cx+38,cy+102, cx+22,cy+130);
        gc.setLineDashes(); // reset
        // "VICTIM" label
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 10));
        gc.setFill(Color.web("#e8e0c8", 0.40));
        gc.fillText("VICTIM", cx-18, cy+150);
    }

    /** Realistic blood splatter: central pool + radial droplets + streaks */
    private void drawBloodSplatter(GraphicsContext gc, Random r, double cx, double cy, double radius, double alpha) {
        // Central pool — irregular blob using bezier
        gc.setFill(Color.web("#6b0000", alpha));
        gc.beginPath();
        int pts = 10;
        double[] bx = new double[pts], by = new double[pts];
        for(int i=0;i<pts;i++){
            double ang = Math.PI*2*i/pts;
            double rad = radius*(0.55 + r.nextDouble()*0.45);
            bx[i]=cx+Math.cos(ang)*rad; by[i]=cy+Math.sin(ang)*rad*0.7;
        }
        gc.moveTo(bx[0],by[0]);
        for(int i=0;i<pts;i++){
            int n=(i+1)%pts;
            double cpx=(bx[i]+bx[n])/2, cpy=(by[i]+by[n])/2;
            gc.quadraticCurveTo(bx[i],by[i],cpx,cpy);
        }
        gc.closePath(); gc.fill();
        // Bright centre highlight (wet blood)
        gc.setFill(Color.web("#aa1111", alpha*0.6));
        gc.fillOval(cx-radius*0.35, cy-radius*0.30, radius*0.7, radius*0.55);
        // Radial droplets
        int numDrops = 8 + (int)(r.nextDouble()*12);
        for(int i=0;i<numDrops;i++){
            double ang = r.nextDouble()*Math.PI*2;
            double dist = radius*(0.9 + r.nextDouble()*1.8);
            double dx=cx+Math.cos(ang)*dist, dy=cy+Math.sin(ang)*dist*0.65;
            double dSize = 2 + r.nextDouble()*8;
            gc.setFill(Color.web("#7a0000", alpha*(0.4+r.nextDouble()*0.5)));
            gc.fillOval(dx-dSize/2, dy-dSize/2, dSize, dSize);
            // Elongated streak from droplet
            if(r.nextDouble()>0.5){
                gc.setStroke(Color.web("#6b0000", alpha*0.5));
                gc.setLineWidth(1.0+r.nextDouble()*1.5);
                gc.strokeLine(dx, dy, dx+Math.cos(ang)*dSize*2, dy+Math.sin(ang)*dSize*1.5);
            }
        }
        // Fine spatter micro-dots
        for(int i=0;i<20;i++){
            double ang=r.nextDouble()*Math.PI*2, dist=radius*(1.2+r.nextDouble()*2.5);
            double mx=cx+Math.cos(ang)*dist, my=cy+Math.sin(ang)*dist*0.6;
            gc.setFill(Color.web("#880000",alpha*0.35));
            double ms=0.8+r.nextDouble()*2.5;
            gc.fillOval(mx-ms/2,my-ms/2,ms,ms);
        }
    }

    /** Blood drip trail between two points */
    private void drawBloodDripTrail(GraphicsContext gc, Random r, double x1, double y1, double x2, double y2) {
        int drops = 14;
        for(int i=0;i<drops;i++){
            double t = (double)i/drops;
            double x=x1+(x2-x1)*t + (r.nextDouble()-0.5)*18;
            double y=y1+(y2-y1)*t + (r.nextDouble()-0.5)*10;
            double size = 3+r.nextDouble()*9*(1-t*0.5);
            gc.setFill(Color.web("#6b0000", 0.55+r.nextDouble()*0.3));
            gc.fillOval(x-size/2, y-size/2, size, size);
            // Teardrop tail
            gc.setStroke(Color.web("#550000",0.40));
            gc.setLineWidth(0.8+size*0.15);
            gc.strokeLine(x,y+size/2, x+(r.nextDouble()-0.5)*6, y+size/2+size*0.8);
        }
    }

    /** Yellow evidence number marker */
    private void drawEvidenceMarker(GraphicsContext gc, double x, double y, String num) {
        // A-frame tent card
        gc.setFill(Color.web("#d4aa00", 0.85));
        double[] xs={x,x+14,x+28,x}; double[] ys={y+22,y,y+22,y+22};
        gc.fillPolygon(xs,ys,3);
        gc.setFill(Color.web("#ffe040",0.9));
        double[] xs2={x+1,x+14,x+27,x+1}; double[] ys2={y+21,y+2,y+21,y+21};
        gc.fillPolygon(xs2,ys2,3);
        gc.setFill(Color.web("#222200",0.9));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        gc.fillText(num, x+11, y+17);
        // Shadow
        gc.setFill(Color.web("#000000",0.35));
        gc.fillOval(x+2, y+22, 24, 5);
    }

    /** Bullet hole with radial cracks */
    private void drawBulletHole(GraphicsContext gc, double x, double y) {
        // Outer impact ring
        gc.setFill(Color.web("#1a1410",0.9)); gc.fillOval(x-14,y-14,28,28);
        // Spiderweb cracks
        gc.setStroke(Color.web("#2a2218",0.9)); gc.setLineWidth(0.7);
        double[] cAngles={0,40,85,130,170,215,255,300};
        for(double ang:cAngles){
            double rad=Math.toRadians(ang);
            double len=12+Math.random()*10;
            gc.strokeLine(x,y, x+Math.cos(rad)*len, y+Math.sin(rad)*len);
            // Secondary crack branch
            double brad=rad+Math.toRadians((Math.random()-0.5)*40);
            gc.strokeLine(x+Math.cos(rad)*len*0.6, y+Math.sin(rad)*len*0.6,
                    x+Math.cos(brad)*len*1.1, y+Math.sin(brad)*len*1.1);
        }
        // Hole centre
        gc.setFill(Color.web("#050403",1.0)); gc.fillOval(x-5,y-5,10,10);
        // Rim highlight
        gc.setStroke(Color.web("#3a3020",0.7)); gc.setLineWidth(1.0);
        gc.strokeOval(x-6,y-6,12,12);
    }

    /** Crime scene tape strip with black/yellow pattern */
    private void drawCrimeSceneTape(GraphicsContext gc, double x1, double y1, double x2, double y2) {
        double dx=x2-x1, dy=y2-y1;
        double len=Math.sqrt(dx*dx+dy*dy);
        double ang=Math.atan2(dy,dx);
        gc.save(); gc.translate(x1,y1); gc.rotate(Math.toDegrees(ang));
        double tapeH=22;
        // Yellow base
        gc.setFill(Color.web("#e8cc00",0.80)); gc.fillRect(0,-tapeH/2,(int)len,tapeH);
        // Black diagonal stripes
        gc.setFill(Color.web("#111100",0.80));
        int stripeW=28;
        for(int sx=-(int)(tapeH);sx<(int)len+stripeW;sx+=stripeW*2){
            double[] sxp={sx,sx+stripeW,sx+stripeW-tapeH,sx-tapeH};
            double[] syp={-tapeH/2,-tapeH/2,tapeH/2,tapeH/2};
            gc.fillPolygon(sxp,syp,4);
        }
        // Text
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 9));
        gc.setFill(Color.web("#111100",0.85));
        for(int tx=10;tx<(int)len-60;tx+=120) gc.fillText("CRIME SCENE  DO NOT CROSS", tx, 4);
        // Border
        gc.setStroke(Color.web("#aa9900",0.60)); gc.setLineWidth(0.8);
        gc.strokeRect(0,-tapeH/2,(int)len,tapeH);
        gc.restore();
    }

    /** Small corkboard with 4 pinned photos + red strings */
    private void drawCorkboard(GraphicsContext gc, Random r, double bx, double by, double bw, double bh) {
        // Cork background
        gc.setFill(Color.web(CORK, 0.22)); gc.fillRect(bx,by,bw,bh);
        gc.setStroke(Color.web("#4a3010",0.7)); gc.setLineWidth(2);
        gc.strokeRect(bx,by,bw,bh);
        // Cork grain
        for(int i=0;i<60;i++){
            double lx=bx+r.nextDouble()*bw, ly=by+r.nextDouble()*bh;
            gc.setStroke(Color.web(CORK_LT, 0.05+r.nextDouble()*0.07));
            gc.setLineWidth(0.5);
            gc.strokeLine(lx,ly,lx+r.nextDouble()*25-12,ly+r.nextDouble()*18-9);
        }
        // 4 photos
        drawPinnedPhoto(gc, r, bx+18,  by+18,  130, 88,  "#cc3333");
        drawPinnedPhoto(gc, r, bx+175, by+30,  120, 80,  "#336699");
        drawPinnedPhoto(gc, r, bx+22,  by+145, 138, 90,  "#cc9933");
        drawPinnedPhoto(gc, r, bx+180, by+140, 125, 88,  "#8b1a1a");
        drawPinnedPhoto(gc, r, bx+40,  by+278, 145, 95,  "#3d7a3d");
        drawPinnedPhoto(gc, r, bx+200, by+285, 135, 92,  "#993399");
        // Red string connections
        gc.setStroke(Color.web("#cc1111",0.55)); gc.setLineWidth(1.3);
        gc.strokeLine(bx+83, by+62,  bx+235, by+70);
        gc.strokeLine(bx+91, by+190, bx+242, by+185);
        gc.strokeLine(bx+83, by+62,  bx+91,  by+190);
        gc.strokeLine(bx+235,by+70,  bx+242, by+185);
        gc.strokeLine(bx+113,by+325, bx+268, by+330);
        // Pushpins
        String[] pCols={"#ff3333","#ffcc00","#33aaff","#33cc55","#ff88bb"};
        for(int i=0;i<10;i++){
            double px=bx+10+r.nextDouble()*(bw-20), py=by+10+r.nextDouble()*(bh-20);
            gc.setFill(Color.web(pCols[i%pCols.length],0.75));
            gc.fillOval(px-4,py-4,8,8);
            gc.setFill(Color.web("#ffffff",0.4)); gc.fillOval(px-2,py-3,3,3);
        }
    }

    /** Pinned photo frame for corkboard */
    private void drawPinnedPhoto(GraphicsContext gc, Random r, double x, double y, double w, double h, String col) {
        double angle=(r.nextDouble()-0.5)*9;
        gc.save(); gc.translate(x+w/2,y+h/2); gc.rotate(angle);
        double ox=-w/2, oy=-h/2;
        // Drop shadow
        gc.setFill(Color.web("#000000",0.45)); gc.fillRect(ox+3,oy+3,w,h);
        // Photo paper
        gc.setFill(Color.web("#c8b888",0.14)); gc.fillRect(ox,oy,w,h);
        gc.setStroke(Color.web("#e0d090",0.30)); gc.setLineWidth(1.5); gc.strokeRect(ox,oy,w,h);
        // Silhouette inside
        gc.setFill(Color.web(col,0.22)); gc.fillOval(ox+w*0.33,oy+h*0.06,w*0.33,h*0.42);
        gc.setFill(Color.web(col,0.14)); gc.fillRect(ox+w*0.16,oy+h*0.48,w*0.68,h*0.46);
        // Bottom caption
        gc.setFill(Color.web("#000000",0.40)); gc.fillRect(ox,oy+h-15,w,15);
        gc.setFont(Font.font("Courier New",8));
        gc.setFill(Color.web("#ffeebb",0.70));
        gc.fillText("SUSPECT FILE",ox+4,oy+h-4);
        // Tape strip
        gc.setFill(Color.web("#e8d860",0.28)); gc.fillRect(ox+w/2-18,oy-5,36,10);
        // Pushpin
        gc.setFill(Color.web("#111",0.9)); gc.fillOval(ox+w/2-4,oy-6,8,8);
        gc.setFill(Color.web("#ff3333",0.95)); gc.fillOval(ox+w/2-3,oy-5,6,6);
        gc.setFill(Color.web("#ffffff",0.4)); gc.fillOval(ox+w/2-2,oy-4,2.5,2.5);
        gc.restore();
    }

    private VBox buildLoginCard() {
        // Badge + title
        Label badge = new Label("⚖");
        badge.setStyle("-fx-font-size:52px;-fx-text-fill:"+AMBER_BR+";-fx-effect:dropshadow(gaussian,"+AMBER+",22,0.4,0,0);");
        ScaleTransition p = new ScaleTransition(Duration.seconds(2.0), badge);
        p.setFromX(1); p.setToX(1.07); p.setFromY(1); p.setToY(1.07);
        p.setCycleCount(Animation.INDEFINITE); p.setAutoReverse(true); p.play();

        Label t1 = styledLabel("CRIME INVESTIGATION SYSTEM", 20, PAPER);
        Label t2 = styledLabel("CLASSIFIED  //  v2.0  //  RESTRICTED ACCESS", 9, TEXT_DIM);
        VBox titleBox = new VBox(5, badge, t1, t2);
        titleBox.setAlignment(Pos.CENTER); titleBox.setPadding(new Insets(0,0,18,0));

        TextField userF = inp("Username");
        PasswordField passF = new PasswordField();
        passF.setPromptText("Password"); passF.setStyle(inpStyle());

        Label errL = new Label();
        errL.setStyle("-fx-text-fill:"+BLOOD_BR+";-fx-font-size:11px;-fx-font-family:'Courier New';");
        errL.setVisible(false);

        Button loginBtn = new Button("◀  AUTHENTICATE  ▶");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle("-fx-background-color:"+AMBER+";-fx-text-fill:#0d0b08;-fx-font-weight:bold;" +
                "-fx-padding:12 20;-fx-background-radius:2;-fx-cursor:hand;-fx-font-family:'Courier New';-fx-font-size:13px;" +
                "-fx-effect:dropshadow(gaussian,"+AMBER+",14,0.3,0,0);");
        loginBtn.setOnMouseEntered(e->loginBtn.setStyle(loginBtn.getStyle().replace(AMBER+"44",AMBER_BR+"44").replace("-fx-background-color:"+AMBER,"-fx-background-color:"+AMBER_BR)));
        loginBtn.setOnMouseExited(e->loginBtn.setStyle(loginBtn.getStyle().replace(AMBER_BR+"44",AMBER+"44").replace("-fx-background-color:"+AMBER_BR,"-fx-background-color:"+AMBER)));

        loginBtn.setOnAction(e -> {
            String u=userF.getText().trim(), pw=passF.getText();
            if(u.isEmpty()||pw.isEmpty()){errL.setText("◀ ALL FIELDS REQUIRED");errL.setVisible(true);return;}
            for(String[] ud:USERS){
                if(ud[0].equals(u)&&ud[1].equals(pw)){
                    currentUser=ud[2];
                    primaryStage.setScene(buildMainScene());
                    primaryStage.setTitle("⚖  CRIME INVESTIGATION SYSTEM  ─  "+currentUser.toUpperCase());
                    primaryStage.setMaximized(true); return;
                }
            }
            errL.setText("◀ ACCESS DENIED: INVALID CREDENTIALS"); errL.setVisible(true); passF.clear();
        });
        passF.setOnAction(e->loginBtn.fire()); userF.setOnAction(e->passF.requestFocus());

        VBox form = new VBox(12, lbl("AGENT ID"), userF, lbl("PASSPHRASE"), passF, errL, loginBtn);
        form.setPadding(new Insets(24,30,30,30));

        VBox card = new VBox();
        card.setStyle("-fx-background-color:#1a1208;-fx-border-color:"+AMBER+" "+SEPIA+" "+SEPIA+" "+AMBER+";" +
                "-fx-border-width:2 1 1 2;-fx-background-radius:3;-fx-border-radius:3;" +
                "-fx-effect:dropshadow(gaussian,rgba(200,130,10,0.4),28,0,0,0);");
        card.setMaxWidth(420);
        Label hdr = new Label("CLASSIFIED ACCESS");
        hdr.setStyle("-fx-font-size:11px;-fx-font-weight:bold;-fx-text-fill:"+SEPIA_LT+";-fx-font-family:'Courier New';-fx-letter-spacing:3px;");
        HBox hBox = new HBox(hdr); hBox.setAlignment(Pos.CENTER); hBox.setPadding(new Insets(12,0,12,0));
        hBox.setStyle("-fx-background-color:#100c06;-fx-border-color:transparent transparent "+SEPIA+" transparent;-fx-border-width:0 0 1 0;");
        card.getChildren().addAll(hBox, titleBox, form);

        Label hint = new Label("Default: admin / admin123");
        hint.setStyle("-fx-text-fill:#1a1408;-fx-font-size:10px;-fx-padding:8 0 0 0;-fx-font-family:'Courier New';");
        VBox outer = new VBox(0, card, hint); outer.setAlignment(Pos.CENTER); outer.setMaxWidth(440);
        return outer;
    }

    // ══════════════════════════════════════════════════════════════════
    //  MAIN SCENE
    // ══════════════════════════════════════════════════════════════════
    private Scene buildMainScene() {
        BorderPane root = new BorderPane(); root.setStyle("-fx-background-color:"+BG_VOID+";");
        VBox topSection = new VBox(0, buildTopBar(), buildTickerBar());
        root.setTop(topSection); root.setLeft(buildSidebar()); root.setCenter(buildCenter());
        return new Scene(root,1200,800);
    }

    /** Scrolling crime ticker below top bar */
    private HBox buildTickerBar() {
        HBox bar=new HBox();bar.setPrefHeight(24);bar.setAlignment(Pos.CENTER_LEFT);bar.setStyle("-fx-background-color:#0a0800;-fx-border-color:"+BLOOD_RED+";-fx-border-width:0 0 1 0;");
        Label tag=new Label("  🔴 LIVE  ");tag.setStyle("-fx-background-color:"+BLOOD_RED+";-fx-text-fill:#fff;-fx-font-size:10px;-fx-font-family:'Courier New';-fx-font-weight:bold;-fx-padding:4 8;");
        Label ticker=new Label("  ⚠ CASE #042 ACTIVE  ///  🔫 ARMED SUSPECT AT LARGE  ///  🧪 FORENSICS: 3 SPECIMENS PENDING  ///  🩸 BLOOD TYPE MATCHED  ///  📡 SURVEILLANCE ACTIVE  ///  🚔 UNITS DEPLOYED  ///  💀 HOMICIDE ONGOING  ///  ⚖ WARRANT ISSUED  ///");
        ticker.setStyle("-fx-text-fill:"+BLOOD_BR+";-fx-font-size:10px;-fx-font-family:'Courier New';");
        TranslateTransition tt=new TranslateTransition(Duration.seconds(22),ticker);tt.setFromX(900);tt.setToX(-2400);tt.setCycleCount(Animation.INDEFINITE);tt.setInterpolator(javafx.animation.Interpolator.LINEAR);tt.play();
        HBox scroll=new HBox(ticker);scroll.setClip(new javafx.scene.shape.Rectangle(10000,24));HBox.setHgrow(scroll,Priority.ALWAYS);bar.getChildren().addAll(tag,scroll);return bar;
    }

    private HBox buildTopBar() {
        HBox bar=new HBox();bar.setAlignment(Pos.CENTER_LEFT);bar.setPrefHeight(52);bar.setStyle("-fx-background-color:"+BG_DARK+";-fx-border-color:"+SEPIA+";-fx-border-width:0 0 2 0;");
        Region accent=new Region();accent.setPrefSize(4,52);accent.setStyle("-fx-background-color:"+AMBER+";-fx-effect:dropshadow(gaussian,"+AMBER+",8,0.5,0,0);");
        Canvas fpIcon=new Canvas(42,42);drawBigFingerprint(fpIcon.getGraphicsContext2D(),21,21,18);
        Label title=new Label("  ⚖  CRIME INVESTIGATION SYSTEM  ─  🔴 CLASSIFIED  ///  🩸 HOMICIDE UNIT  ///  🔫 ARMED & DANGEROUS");
        title.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:"+AMBER_BR+";-fx-font-family:'Courier New';");
        Region sp=new Region();HBox.setHgrow(sp,Priority.ALWAYS);
        statusLabel=new Label("● SYSTEM ONLINE");statusLabel.setStyle("-fx-text-fill:"+NEON_GRN+";-fx-font-size:11px;-fx-font-family:'Courier New';-fx-padding:0 16 0 0;");
        Label agentL=new Label("🕵 AGENT: "+currentUser.toUpperCase());agentL.setStyle("-fx-text-fill:"+TEXT_DIM+";-fx-font-size:11px;-fx-font-family:'Courier New';");
        Button out=new Button("◀ 🔒 LOGOUT");out.setStyle("-fx-background-color:transparent;-fx-text-fill:"+BLOOD_RED+";-fx-border-color:"+SEPIA+";-fx-border-radius:2;-fx-padding:5 12;-fx-cursor:hand;-fx-font-family:'Courier New';-fx-font-size:11px;");
        out.setOnAction(e->{primaryStage.setScene(buildLoginScene());primaryStage.setMaximized(false);primaryStage.setWidth(980);primaryStage.setHeight(700);primaryStage.centerOnScreen();});
        HBox.setMargin(out,new Insets(0,8,0,12));bar.getChildren().addAll(accent,fpIcon,title,sp,statusLabel,agentL,out);return bar;
    }

    private VBox buildSidebar() {
        VBox sb=new VBox(2);sb.setPadding(new Insets(0,0,12,0));sb.setPrefWidth(195);sb.setStyle("-fx-background-color:"+BG_DARK+";-fx-border-color:"+SEPIA+";-fx-border-width:0 2 0 0;");
        Canvas cork=new Canvas(195,130);drawSidebarCorkboard(cork.getGraphicsContext2D());sb.getChildren().add(cork);
        VBox nav=new VBox(2);nav.setPadding(new Insets(8,8,8,8));nav.getChildren().add(navLbl("◈  MODULES"));
        Object[][] mods={{"👤","SUSPECTS","Records"},{"🔗","INVESTIGATE","Investigate"},{"📁","CASES","Cases"},{"🧪","EVIDENCE","Evidence"},{"📋","LOG & UNDO","Log"}};
        for(Object[] m:mods){Button b=sideBtn(m[0]+"  "+m[1]);b.setOnAction(e->openModule((String)m[2]));nav.getChildren().add(b);}
        nav.getChildren().add(new Separator());nav.getChildren().add(navLbl("◈  QUICK ACTIONS"));
        Button statsBtn=sideBtn("📊  STATISTICS");statsBtn.setOnAction(e->{capture(rm::printStatistics);showConsole();});
        Button undoBtn=sideBtn("↩  UNDO LAST");undoBtn.setOnAction(e->{capture(()->lm.undoLastAction());showConsole();});
        Button clrBtn=sideBtn("🗑  CLEAR LOG");clrBtn.setOnAction(e->{if(outputArea!=null)outputArea.clear();});
        nav.getChildren().addAll(statsBtn,undoBtn,clrBtn);
        Region sp=new Region();VBox.setVgrow(sp,Priority.ALWAYS);nav.getChildren().add(sp);
        Label ver=new Label("  v2.0  ─  DSA PROJECT");ver.setStyle("-fx-text-fill:#1a1408;-fx-font-size:10px;-fx-font-family:'Courier New';");nav.getChildren().add(ver);
        VBox.setVgrow(nav,Priority.ALWAYS);sb.getChildren().add(nav);return sb;
    }

    /** Mini corkboard drawn on sidebar canvas */
    private void drawSidebarCorkboard(GraphicsContext gc) {
        Random r = new Random(7);
        gc.setFill(Color.web("#4a3418",0.85)); gc.fillRect(0,0,195,130);
        for(int i=0;i<50;i++){double lx=r.nextDouble()*195,ly=r.nextDouble()*130;gc.setStroke(Color.web(CORK_LT,0.06+r.nextDouble()*0.06));gc.setLineWidth(0.5);gc.strokeLine(lx,ly,lx+r.nextDouble()*20-10,ly+r.nextDouble()*12-6);}
        gc.setFill(Color.web("#000",0.04));for(int y=0;y<130;y+=2)gc.fillRect(0,y,195,1);
        drawPinnedPhoto(gc,r,8,8,76,60,"#cc3333"); drawPinnedPhoto(gc,r,110,12,70,55,"#336699"); drawPinnedPhoto(gc,r,55,68,80,50,"#cc9933");
        gc.setStroke(Color.web("#cc1111",0.65));gc.setLineWidth(1.2);
        gc.strokeLine(46,38,145,40);gc.strokeLine(95,93,145,40);gc.strokeLine(46,38,95,93);
        gc.setFont(Font.font("Courier New",FontWeight.BOLD,8)); gc.setFill(Color.web(AMBER,0.55));
        gc.fillText("🩸 ACTIVE BOARD",6,122);
        gc.setStroke(Color.web(SEPIA,0.6));gc.setLineWidth(2);gc.strokeRect(0,0,195,130);
    }

    private BorderPane buildCenter() {
        mainTabs = new TabPane(); mainTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        mainTabs.setStyle("-fx-background-color:"+BG_VOID+";-fx-focus-color:transparent;-fx-faint-focus-color:transparent;");
        Tab dashTab=new Tab("  🏠 BOARD  ");   dashTab.setContent(buildDashboard());
        Tab gallTab=new Tab("  🃏 CASE FILES  "); gallTab.setContent(buildCaseGallery());
        Tab conTab=new Tab("  📟 CONSOLE  "); conTab.setContent(buildConsole());
        mainTabs.getTabs().addAll(dashTab,gallTab,conTab);
        return new BorderPane(mainTabs);
    }

    // ── DASHBOARD ─────────────────────────────────────────────────────
    private ScrollPane buildDashboard() {
        VBox dash=new VBox(18);dash.setPadding(new Insets(20));dash.setStyle("-fx-background-color:"+BG_VOID+";");
        Canvas banner=new Canvas(1100,120);drawDashboardBanner(banner.getGraphicsContext2D());
        statSuspects=numLbl(BLOOD_RED);statCrimes=numLbl(AMBER);statEvidence=numLbl("#8844cc");statOpenCases=numLbl(NEON_GRN);
        HBox stats=new HBox(12,statCard("🩸 SUSPECTS",statSuspects,BLOOD_RED),statCard("💀 CRIMES",statCrimes,AMBER),statCard("🧪 EVIDENCE",statEvidence,"#8844cc"),statCard("📁 OPEN CASES",statOpenCases,NEON_GRN));
        FlowPane quickBtns=new FlowPane(10,10);
        Object[][] ops={{"👤  ADD SUSPECT","Records",BLOOD_RED},{"💀  ADD CRIME","Records",AMBER},{"🧪  ADD EVIDENCE","Records","#8844cc"},{"🔗  LINK RECORDS","Investigate","#1a4f8b"},{"📁  CASE QUEUE","Cases",NEON_GRN},{"📜  WARRANTS","Investigate",SEPIA}};
        for(Object[] op:ops){Button b=dashBtn((String)op[0],(String)op[2]);b.setOnAction(e->openModule((String)op[1]));quickBtns.getChildren().add(b);}
        suspectRow=new HBox(14);suspectRow.setStyle("-fx-padding:4 0;");rebuildSuspectGallery();
        evidenceRow=new HBox(14);rebuildEvidenceGallery();
        dash.getChildren().addAll(banner,stats,secLbl("◈  🚔 QUICK OPERATIONS"),quickBtns,secLbl("◈  👤 SUSPECT PROFILES"),suspectRow,secLbl("◈  🧪 EVIDENCE LOCKER"),evidenceRow);
        ScrollPane sp=new ScrollPane(dash);sp.setFitToWidth(true);sp.setStyle("-fx-background-color:"+BG_VOID+";-fx-background:transparent;-fx-border-color:transparent;");return sp;
    }

    /** Draws the wide investigation board banner inside the dashboard */
    private void drawDashboardBanner(GraphicsContext gc) {
        Random r = new Random(13);
        gc.setFill(Color.web("#0d0a06")); gc.fillRect(0,0,1100,120);
        for(int i=0;i<18;i++){gc.setStroke(Color.web("#1e1a10",0.4));gc.setLineWidth(0.4);gc.strokeLine(r.nextDouble()*1100,r.nextDouble()*120,r.nextDouble()*1100,r.nextDouble()*120);}
        drawBloodSplatter(gc,r,60,65,45,0.55); drawBloodSplatter(gc,r,110,30,20,0.45);
        drawBigFingerprint(gc,200,60,70);
        gc.setFill(Color.web(CORK,0.18)); gc.fillRoundRect(280,10,380,100,8,8);
        gc.setStroke(Color.web(SEPIA,0.5)); gc.setLineWidth(1.5); gc.strokeRoundRect(280,10,380,100,8,8);
        for(int i=0;i<30;i++){double lx=285+r.nextDouble()*370,ly=14+r.nextDouble()*92;gc.setStroke(Color.web(CORK_LT,0.06));gc.setLineWidth(0.4);gc.strokeLine(lx,ly,lx+r.nextDouble()*15-7,ly+r.nextDouble()*10-5);}
        drawPinnedPhoto(gc,r,292,16,100,85,"#cc3333"); drawPinnedPhoto(gc,r,412,20,95,80,"#336699"); drawPinnedPhoto(gc,r,522,18,125,82,"#cc9933");
        gc.setStroke(Color.web("#cc1111",0.60)); gc.setLineWidth(1.2);
        gc.strokeLine(342,58,460,60); gc.strokeLine(460,60,585,59); gc.strokeLine(342,58,460,100);
        drawBulletHole(gc,730,30); drawBulletHole(gc,755,45);
        drawCrimeSceneTape(gc,700,85,900,105);
        drawEvidenceMarker(gc,920,30,"A"); drawEvidenceMarker(gc,970,55,"B");
        drawBigFingerprint(gc,1050,65,55);
        gc.setFont(Font.font("Courier New",FontWeight.BOLD,20)); gc.setFill(Color.web(AMBER_BR,0.90));
        gc.fillText("◈  🔴 ACTIVE INVESTIGATION BOARD  ─  CLASSIFIED",20,115);
        gc.setFill(Color.web("#000",0.035)); for(int y=0;y<120;y+=2)gc.fillRect(0,y,1100,1);
        RadialGradient vig=new RadialGradient(0,0,0.5,0.5,0.9,true,CycleMethod.NO_CYCLE,new Stop(0,Color.TRANSPARENT),new Stop(1,Color.web("#000",0.55)));
        gc.setFill(vig); gc.fillRect(0,0,1100,120);
    }

    private void rebuildSuspectGallery() {
        if(suspectRow==null)return; suspectRow.getChildren().clear();
        String[] cols={BLOOD_RED,"#8e44ad","#c0550d","#1a4f8b","#006644","#7f6000"}; int added=0;
        for(int i=1;i<=9999&&added<8;i++){entities.Suspect s=rm.getSuspect(i);if(s!=null){String col=cols[added%cols.length];
            String icon="Wanted".equals(s.status)?"⚠":"Arrested".equals(s.status)?"🔒":"Cleared".equals(s.status)?"✓":"🔍";
            String crL="UNKNOWN";entities.ConnectionNode cn=s.connections.head;if(cn!=null){entities.Crime c2=rm.getCrime(cn.entityID);if(c2!=null)crL=c2.type.toUpperCase();}
            suspectRow.getChildren().add(suspectCard(s.name.toUpperCase(),crL,col,++added,s.status.toUpperCase(),icon));}}
        if(added==0)suspectRow.getChildren().add(emptyLbl("NO SUSPECTS ON FILE  ─  ADD RECORDS TO BEGIN"));
    }

    private void rebuildEvidenceGallery() {
        if(evidenceRow==null)return; evidenceRow.getChildren().clear();
        String[] icons={"🔪","🖐","📷","🧬","📄","💊","🔫"};String[] cols={BLOOD_RED,"#8e44ad","#1a4f8b","#006644","#7f6000","#0e6b8b","#7f0000"}; int added=0;
        for(int i=1;i<=9999&&added<7;i++){entities.Evidence ev=rm.getEvidence(i);if(ev!=null)evidenceRow.getChildren().add(evCard(icons[added%icons.length],ev.type.toUpperCase(),ev.description,ev.verificationStatus.toUpperCase(),cols[added++%cols.length]));}
        if(added==0)evidenceRow.getChildren().add(emptyLbl("NO EVIDENCE LOGGED"));
    }

    private void rebuildCaseFilesPane() {
        if(caseFilesPane==null)return; caseFilesPane.getChildren().clear(); boolean any=false;
        for(int i=1;i<=9999;i++){entities.Crime c=rm.getCrime(i);
            if(c!=null){caseFilesPane.getChildren().add(caseCard("CASE #"+String.format("%03d",c.id),c.type.toUpperCase()+" @ "+c.location,c.severity!=null?c.severity.toUpperCase():"MEDIUM",c.status!=null?c.status.toUpperCase():"OPEN"));any=true;}
        }
        if(!any)caseFilesPane.getChildren().add(emptyLbl("NO CASES ON FILE"));
    }

    private void refreshDashboard() {
        if(statSuspects==null)return;
        Platform.runLater(()->{statSuspects.setText(String.valueOf(rm.getSuspectCount()));statCrimes.setText(String.valueOf(rm.getCrimeCount()));statEvidence.setText(String.valueOf(rm.getEvidenceCount()));
            int open=0;for(int i=1;i<=9999;i++){entities.Crime c=rm.getCrime(i);if(c!=null&&"Open".equals(c.status))open++;}statOpenCases.setText(String.valueOf(open));
            rebuildSuspectGallery();rebuildEvidenceGallery();rebuildCaseFilesPane();});
    }

    private ScrollPane buildCaseGallery() {
        VBox g=new VBox(16);g.setPadding(new Insets(20));g.setStyle("-fx-background-color:"+BG_VOID+";");
        Canvas tb=new Canvas(1000,38);GraphicsContext gct=tb.getGraphicsContext2D();
        gct.setFill(Color.web(BG_VOID));gct.fillRect(0,0,1000,38);drawCrimeSceneTape(gct,-10,6,540,32);drawCrimeSceneTape(gct,560,6,1010,32);
        Label hdr=new Label("  🃏  CASE FILE ARCHIVES  ─  ⚖ TOP SECRET  ///  🔴 CLASSIFIED");
        hdr.setStyle("-fx-font-size:14px;-fx-font-weight:bold;-fx-text-fill:"+AMBER_BR+";-fx-font-family:'Courier New';-fx-padding:4 0;");
        caseFilesPane=new FlowPane(16,16);caseFilesPane.setPrefWrapLength(900);rebuildCaseFilesPane();
        g.getChildren().addAll(tb,hdr,caseFilesPane);ScrollPane sp=new ScrollPane(g);sp.setFitToWidth(true);sp.setStyle("-fx-background-color:"+BG_VOID+";-fx-background:transparent;-fx-border-color:transparent;");return sp;
    }

    private VBox buildConsole() {
        Canvas cb=new Canvas(900,28);GraphicsContext gcb=cb.getGraphicsContext2D();
        gcb.setFill(Color.web(BG_DARK));gcb.fillRect(0,0,900,28);gcb.setFill(Color.web(AMBER,0.08));for(int y=0;y<28;y+=3)gcb.fillRect(0,y,900,1);
        gcb.setFont(Font.font("Courier New",FontWeight.BOLD,10));gcb.setFill(Color.web(TEXT_DIM,0.5));
        gcb.fillText("  📟  OPERATION CONSOLE  ─  📡 LIVE OUTPUT  ///  🔒 ENCRYPTED  ///  ⚠ LAW ENFORCEMENT ONLY",0,18);
        gcb.setStroke(Color.web(SEPIA,0.5));gcb.setLineWidth(1);gcb.strokeLine(0,27,900,27);
        outputArea=new TextArea("╔══════════════════════════════╗\n║  CRIME INVESTIGATION  v2.0  ║\n╚══════════════════════════════╝\n🕵 AGENT: "+currentUser.toUpperCase()+"\n🔒 STATUS: AUTHENTICATED\n────────────────────────────────\nSELECT A MODULE...\n\n");
        outputArea.setEditable(false);outputArea.setWrapText(true);outputArea.setStyle("-fx-control-inner-background:"+BG_VOID+";-fx-text-fill:"+PAPER+";-fx-font-family:'Courier New';-fx-font-size:13px;-fx-border-color:transparent;");
        VBox.setVgrow(outputArea,Priority.ALWAYS);VBox pane=new VBox(cb,outputArea);pane.setStyle("-fx-background-color:"+BG_VOID+";");VBox.setVgrow(pane,Priority.ALWAYS);return pane;
    }

    private void showConsole(){if(mainTabs!=null)mainTabs.getSelectionModel().select(2);}

    // ══════════════════════════════════════════════════════════════════
    //  MODULE WINDOWS
    // ══════════════════════════════════════════════════════════════════
    private void openModule(String tag){
        switch(tag){case"Records":recordsWindow();break;case"Investigate":investigateWindow();break;
            case"Cases":casesWindow();break;case"Evidence":evidenceWindow();break;case"Log":logWindow();break;}
    }

    private void recordsWindow(){
        Stage s=modStage("👤  RECORDS MANAGEMENT",580,520); TabPane tp=new TabPane();
        tp.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);styleTP(tp);
        tp.getTabs().addAll(addSuspectTab(),addCrimeTab(),addEvidenceTab(),searchTab());
        s.setScene(new Scene(wrap(tp),580,520));s.show();
    }

    private Tab addSuspectTab(){
        Tab t=dTab("👤 Suspect");
        TextField id=inp("ID"),name=inp("Full Name"),age=inp("Age"),addr=inp("Address");
        ComboBox<String> st=combo("Wanted","Under Watch","Cleared");
        Button btn=mBtn("➕  ADD SUSPECT",BLOOD_RED);Label fb=fb();
        btn.setOnAction(e->{try{if(id.getText().trim().isEmpty()||name.getText().trim().isEmpty()){setFB(fb,"ALL FIELDS REQUIRED",false);return;}
            capture(()->rm.addSuspect(Integer.parseInt(id.getText().trim()),name.getText().trim(),Integer.parseInt(age.getText().trim()),addr.getText().trim(),st.getValue()));
            setFB(fb,"SUSPECT ADDED",true);clr(id,name,age,addr);}catch(NumberFormatException ex){setFB(fb,"ID/AGE MUST BE NUMBERS",false);}});
        t.setContent(form(new String[]{"SUSPECT ID","FULL NAME","AGE","ADDRESS","STATUS"},new Control[]{id,name,age,addr,st},btn,fb));return t;
    }

    private Tab addCrimeTab(){
        Tab t=dTab("💀 Crime");
        TextField id=inp("ID"),date=inp("YYYY-MM-DD"),loc=inp("Location");
        ComboBox<String> type=combo("Murder","Robbery","Fraud","Assault","Kidnapping","Other"),sev=combo("Low","Medium","High");
        Button btn=mBtn("➕  LOG CRIME",AMBER);Label fb=fb();
        btn.setOnAction(e->{try{if(id.getText().trim().isEmpty()){setFB(fb,"REQUIRED FIELDS MISSING",false);return;}
            capture(()->rm.addCrime(Integer.parseInt(id.getText().trim()),type.getValue(),date.getText().trim(),loc.getText().trim(),sev.getValue()));
            setFB(fb,"CRIME LOGGED",true);clr(id,date,loc);}catch(NumberFormatException ex){setFB(fb,"ID MUST BE NUMBER",false);}});
        t.setContent(form(new String[]{"CRIME ID","TYPE","DATE","LOCATION","SEVERITY"},new Control[]{id,type,date,loc,sev},btn,fb));return t;
    }

    private Tab addEvidenceTab(){
        Tab t=dTab("🧪 Evidence");
        TextField id=inp("ID"),desc=inp("Description"),cid=inp("Case ID"),date=inp("YYYY-MM-DD");
        ComboBox<String> type=combo("Weapon","Fingerprint","CCTV","Document","DNA","Other");
        Button btn=mBtn("➕  ADD EVIDENCE","#8844cc");Label fb=fb();
        btn.setOnAction(e->{try{if(id.getText().trim().isEmpty()||desc.getText().trim().isEmpty()){setFB(fb,"REQUIRED FIELDS MISSING",false);return;}
            capture(()->rm.addEvidence(Integer.parseInt(id.getText().trim()),type.getValue(),desc.getText().trim(),Integer.parseInt(cid.getText().trim()),date.getText().trim()));
            setFB(fb,"EVIDENCE LOGGED",true);clr(id,desc,cid,date);}catch(NumberFormatException ex){setFB(fb,"ID/CASE ID MUST BE NUMBERS",false);}});
        t.setContent(form(new String[]{"EVIDENCE ID","TYPE","DESCRIPTION","CASE ID","DATE"},new Control[]{id,type,desc,cid,date},btn,fb));return t;
    }

    private Tab searchTab(){
        Tab t=dTab("🔍 Search");
        VBox box=new VBox(12);box.setPadding(new Insets(16));box.setStyle("-fx-background-color:"+BG_CARD+";");
        box.getChildren().add(secLbl("◈ SEARCH BY ID"));
        TextField sid=inp("Record ID");ComboBox<String> what=combo("Suspect","Crime","Evidence");
        Button search=mBtn("🔍  SEARCH","#1a4f8b");Label fb=fb();
        search.setOnAction(e->{try{int i=Integer.parseInt(sid.getText().trim());
            switch(what.getValue()){case"Suspect":capture(()->rm.searchSuspect(i));break;case"Crime":capture(()->rm.searchCrime(i));break;default:capture(()->rm.searchEvidence(i));}
            setFB(fb,"DONE",true);showConsole();}catch(NumberFormatException ex){setFB(fb,"ENTER VALID ID",false);}});
        HBox row=new HBox(8,sid,what,search);HBox.setHgrow(sid,Priority.ALWAYS);
        box.getChildren().addAll(row,fb,new Separator(),secLbl("◈ VIEW ALL RECORDS"));
        Button vS=mBtn("ALL SUSPECTS",BLOOD_RED),vC=mBtn("ALL CRIMES",AMBER),vE=mBtn("ALL EVIDENCE","#8844cc");
        vS.setOnAction(e->{capture(rm::viewAllSuspects);showConsole();});
        vC.setOnAction(e->{capture(rm::viewAllCrimes);showConsole();});
        vE.setOnAction(e->{capture(rm::viewAllEvidence);showConsole();});
        box.getChildren().add(new FlowPane(8,8,vS,vC,vE));
        ScrollPane sp=new ScrollPane(box);sp.setFitToWidth(true);sp.setStyle("-fx-background-color:"+BG_CARD+";-fx-background:transparent;");
        t.setContent(sp);return t;
    }

    private void investigateWindow(){
        Stage s=modStage("🔗  INVESTIGATION & WARRANTS",540,540);
        TabPane tp=new TabPane();tp.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);styleTP(tp);
        Tab t1=dTab("🔗 S→Crime");TextField sid1=inp("Suspect ID"),cid1=inp("Crime ID");Button b1=mBtn("🔗  LINK SUSPECT → CRIME","#1a4f8b");Label fb1=fb();
        b1.setOnAction(e->{try{capture(()->{im.linkSuspectToCrime(Integer.parseInt(sid1.getText().trim()),Integer.parseInt(cid1.getText().trim()));cm.updateCaseScore(Integer.parseInt(cid1.getText().trim()));cm.updateMostWanted(Integer.parseInt(sid1.getText().trim()));});setFB(fb1,"LINK ESTABLISHED",true);clr(sid1,cid1);showConsole();}catch(Exception ex){setFB(fb1,"INVALID INPUT",false);}});
        t1.setContent(form(new String[]{"SUSPECT ID","CRIME ID"},new Control[]{sid1,cid1},b1,fb1));
        Tab t2=dTab("🔗 C→Evidence");TextField cid2=inp("Crime ID"),eid2=inp("Evidence ID");Button b2=mBtn("🔗  LINK CRIME → EVIDENCE","#8844cc");Label fb2=fb();
        b2.setOnAction(e->{try{capture(()->{im.linkCrimeToEvidence(Integer.parseInt(cid2.getText().trim()),Integer.parseInt(eid2.getText().trim()));cm.updateCaseScore(Integer.parseInt(cid2.getText().trim()));});setFB(fb2,"EVIDENCE LINKED",true);clr(cid2,eid2);showConsole();}catch(Exception ex){setFB(fb2,"INVALID INPUT",false);}});
        t2.setContent(form(new String[]{"CRIME ID","EVIDENCE ID"},new Control[]{cid2,eid2},b2,fb2));
        Tab t3=dTab("🔗 S↔S");TextField s1f=inp("Suspect ID 1"),s2f=inp("Suspect ID 2");Button b3=mBtn("🔗  MARK AS ACCOMPLICES",BLOOD_RED);Label fb3=fb();
        b3.setOnAction(e->{try{capture(()->im.linkSuspectToSuspect(Integer.parseInt(s1f.getText().trim()),Integer.parseInt(s2f.getText().trim())));setFB(fb3,"ACCOMPLICE LINK CREATED",true);clr(s1f,s2f);showConsole();}catch(Exception ex){setFB(fb3,"INVALID INPUT",false);}});
        t3.setContent(form(new String[]{"SUSPECT ID 1","SUSPECT ID 2"},new Control[]{s1f,s2f},b3,fb3));
        Tab t4=dTab("🔍 Investigate");VBox inv=new VBox(10);inv.setPadding(new Insets(16));inv.setStyle("-fx-background-color:"+BG_CARD+";");
        TextField invId=inp("Suspect ID");Button b4=mBtn("🔍  INVESTIGATE","#1a4f8b");Label fb4=fb();
        b4.setOnAction(e->{try{capture(()->im.investigateSuspect(Integer.parseInt(invId.getText().trim())));setFB(fb4,"DONE",true);showConsole();}catch(Exception ex){setFB(fb4,"INVALID ID",false);}});
        TextField hId=inp("Suspect ID");Button b5=mBtn("📜  VIEW HISTORY",AMBER);Label fb5=fb();
        b5.setOnAction(e->{try{capture(()->im.viewCriminalHistory(Integer.parseInt(hId.getText().trim())));setFB(fb5,"DONE",true);showConsole();}catch(Exception ex){setFB(fb5,"INVALID ID",false);}});
        TextField hSid=inp("Suspect ID"),hYr=inp("Year"),hCt=inp("Crime Type"),hCid=inp("Case ID");
        ComboBox<String> verdict=combo("Convicted","Acquitted","Under Trial");Button b6=mBtn("➕  ADD HISTORY",NEON_GRN);Label fb6=fb();
        b6.setOnAction(e->{try{capture(()->im.addHistory(Integer.parseInt(hSid.getText().trim()),Integer.parseInt(hYr.getText().trim()),hCt.getText().trim(),Integer.parseInt(hCid.getText().trim()),verdict.getValue()));setFB(fb6,"HISTORY ADDED",true);clr(hSid,hYr,hCt,hCid);showConsole();}catch(Exception ex){setFB(fb6,"INVALID INPUT",false);}});
        inv.getChildren().addAll(secLbl("◈ INVESTIGATE SUSPECT"),invId,b4,fb4,new Separator(),secLbl("◈ CRIMINAL HISTORY"),hId,b5,fb5,new Separator(),secLbl("◈ ADD HISTORY ENTRY"),lbl("SUSPECT ID"),hSid,lbl("YEAR"),hYr,lbl("CRIME TYPE"),hCt,lbl("CASE ID"),hCid,lbl("VERDICT"),verdict,b6,fb6);
        ScrollPane sp4=new ScrollPane(inv);sp4.setFitToWidth(true);sp4.setStyle("-fx-background-color:"+BG_CARD+";-fx-background:transparent;");
        t4.setContent(sp4);
        Tab t5=dTab("📜 Warrants");VBox wb=new VBox(12);wb.setPadding(new Insets(16));wb.setStyle("-fx-background-color:"+BG_CARD+";");
        TextField wId1=inp("Suspect ID"),wId2=inp("Suspect ID");Button bChk=mBtn("📄  CHECK & ISSUE WARRANT",AMBER),bExe=mBtn("🚔  EXECUTE WARRANT (ARREST)",BLOOD_RED),bVW=mBtn("📋  VIEW ALL WARRANTS",SEPIA);Label wFb=fb();
        bChk.setOnAction(e->{try{capture(()->im.checkAndIssueWarrant(Integer.parseInt(wId1.getText().trim())));setFB(wFb,"WARRANT CHECK DONE",true);wId1.clear();showConsole();}catch(Exception ex){setFB(wFb,"INVALID ID",false);}});
        bExe.setOnAction(e->{try{capture(()->im.executeWarrant(Integer.parseInt(wId2.getText().trim())));setFB(wFb,"SUSPECT ARRESTED",true);wId2.clear();showConsole();}catch(Exception ex){setFB(wFb,"INVALID ID",false);}});
        bVW.setOnAction(e->{capture(im::viewWarrants);showConsole();});
        wb.getChildren().addAll(secLbl("◈ WARRANT OPERATIONS"),lbl("CHECK & ISSUE — SUSPECT ID"),wId1,bChk,new Separator(),lbl("EXECUTE — SUSPECT ID"),wId2,bExe,new Separator(),bVW,wFb);
        ScrollPane spW=new ScrollPane(wb);spW.setFitToWidth(true);spW.setStyle("-fx-background-color:"+BG_CARD+";-fx-background:transparent;");
        t5.setContent(spW);
        tp.getTabs().addAll(t1,t2,t3,t4,t5);
        s.setScene(new Scene(wrap(tp),540,540));s.show();
    }

    private void casesWindow(){
        Stage s=modStage("📁  CASE MANAGEMENT",560,480);
        VBox box=new VBox(12);box.setPadding(new Insets(16));box.setStyle("-fx-background-color:"+BG_CARD+";");
        TextField addCId=inp("Crime ID");Button bAdd=mBtn("➕  ADD TO QUEUE","#1a4f8b"),bView=mBtn("📋  VIEW QUEUE",SEPIA),bTop=mBtn("⭐  HIGHEST PRIORITY",AMBER);Label fb1=fb();
        bAdd.setOnAction(e->{try{capture(()->cm.addCaseToPQ(Integer.parseInt(addCId.getText().trim())));setFB(fb1,"ADDED",true);addCId.clear();showConsole();}catch(Exception ex){setFB(fb1,"INVALID ID",false);}});
        bView.setOnAction(e->{capture(cm::viewPriorityQueue);showConsole();});bTop.setOnAction(e->{capture(cm::getHighestPriorityCase);showConsole();});
        TextField closeCId=inp("Crime ID");Button bClose=mBtn("✅  CLOSE CASE","#006644");Label fb2=fb();
        bClose.setOnAction(e->{try{capture(()->cm.closeCase(Integer.parseInt(closeCId.getText().trim())));setFB(fb2,"CASE CLOSED",true);closeCId.clear();showConsole();}catch(Exception ex){setFB(fb2,"INVALID ID",false);}});
        TextField coldDays=inp("Threshold Days");Button bCold=mBtn("❄  DETECT COLD CASES",CYAN),bVCold=mBtn("📋  VIEW COLD CASES",SEPIA);Label fb3=fb();
        bCold.setOnAction(e->{try{capture(()->cm.detectColdCases(Integer.parseInt(coldDays.getText().trim())));setFB(fb3,"SCAN COMPLETE",true);showConsole();}catch(Exception ex){setFB(fb3,"INVALID INPUT",false);}});
        bVCold.setOnAction(e->{capture(cm::viewColdCases);showConsole();});
        Button bMW=mBtn("🎯  VIEW MOST WANTED",BLOOD_RED);bMW.setOnAction(e->{capture(cm::viewMostWanted);showConsole();});
        box.getChildren().addAll(secLbl("◈ PRIORITY QUEUE"),new HBox(8,addCId,bAdd),fb1,new HBox(8,bView,bTop),new Separator(),secLbl("◈ CLOSE CASE"),closeCId,bClose,fb2,new Separator(),secLbl("◈ COLD CASE DETECTION"),new HBox(8,coldDays,bCold),fb3,bVCold,new Separator(),secLbl("◈ MOST WANTED"),bMW);
        ScrollPane sp=new ScrollPane(box);sp.setFitToWidth(true);sp.setStyle("-fx-background-color:"+BG_CARD+";-fx-background:transparent;");
        s.setScene(new Scene(wrap(sp),560,480));s.show();
    }

    private void evidenceWindow(){
        Stage s=modStage("🧪  EVIDENCE VERIFICATION LAB",440,280);
        VBox box=new VBox(12);box.setPadding(new Insets(16));box.setStyle("-fx-background-color:"+BG_CARD+";");
        TextField subId=inp("Evidence ID");Button bSub=mBtn("📤  SUBMIT","#1a4f8b"),bVer=mBtn("✅  VERIFY NEXT","#006644"),bRej=mBtn("❌  REJECT NEXT",BLOOD_RED),bView=mBtn("📋  VIEW QUEUE",SEPIA);Label fb=fb();
        bSub.setOnAction(e->{try{capture(()->em.submitForVerification(Integer.parseInt(subId.getText().trim())));setFB(fb,"SUBMITTED",true);subId.clear();showConsole();}catch(Exception ex){setFB(fb,"INVALID ID",false);}});
        bVer.setOnAction(e->{capture(em::verifyNext);setFB(fb,"VERIFIED",true);showConsole();});
        bRej.setOnAction(e->{capture(em::rejectNext);setFB(fb,"REJECTED",true);showConsole();});
        bView.setOnAction(e->{capture(em::viewVerificationQueue);showConsole();});
        box.getChildren().addAll(secLbl("◈ EVIDENCE VERIFICATION QUEUE"),new HBox(8,subId,bSub),fb,new Separator(),new HBox(8,bVer,bRej,bView));
        s.setScene(new Scene(wrap(box),440,280));s.show();
    }

    private void logWindow(){
        Stage s=modStage("📋  DETECTIVE LOG & UNDO TRAIL",360,220);
        VBox box=new VBox(10);box.setPadding(new Insets(16));box.setStyle("-fx-background-color:"+BG_CARD+";");
        Button bL=mBtn("📋  VIEW DETECTIVE LOG","#1a4f8b"),bT=mBtn("🔁  VIEW UNDO TRAIL",AMBER),bU=mBtn("↩  UNDO LAST ACTION",BLOOD_RED);
        bL.setMaxWidth(Double.MAX_VALUE);bT.setMaxWidth(Double.MAX_VALUE);bU.setMaxWidth(Double.MAX_VALUE);
        bL.setOnAction(e->{capture(lm::viewLog);showConsole();});bT.setOnAction(e->{capture(lm::viewUndoTrail);showConsole();});bU.setOnAction(e->{capture(()->lm.undoLastAction());showConsole();});
        box.getChildren().addAll(secLbl("◈ AUDIT TRAIL"),bL,bT,bU);
        s.setScene(new Scene(wrap(box),360,220));s.show();
    }

    // ══════════════════════════════════════════════════════════════════
    //  CARD BUILDERS
    // ══════════════════════════════════════════════════════════════════
    private VBox suspectCard(String name, String crime, String col, int num, String status, String icon) {
        VBox card=new VBox(0);card.setPrefWidth(155);
        card.setStyle("-fx-background-color:"+BG_CARD+";-fx-border-color:"+col+";-fx-border-width:1;-fx-background-radius:4;-fx-border-radius:4;-fx-effect:dropshadow(gaussian,"+col+",10,0.2,0,0);");
        card.setCursor(javafx.scene.Cursor.HAND);
        Canvas ph=new Canvas(155,100);drawSuspectPhoto(ph.getGraphicsContext2D(),col,num);
        VBox inf=new VBox(3);inf.setPadding(new Insets(7,10,10,10));inf.setStyle("-fx-background-color:"+BG_DARK+";");
        Label nL=new Label(name);nL.setStyle("-fx-font-size:11px;-fx-font-weight:bold;-fx-text-fill:"+PAPER+";-fx-font-family:'Courier New';");
        Label cL=new Label("◈ "+crime);cL.setStyle("-fx-font-size:10px;-fx-text-fill:"+col+";-fx-font-family:'Courier New';");
        String sc="Wanted".equals(status)?BLOOD_RED:"Arrested".equals(status)?"#666":"Cleared".equals(status)?NEON_GRN:AMBER;
        Label sL=new Label(icon+" "+status);sL.setStyle("-fx-font-size:9px;-fx-text-fill:"+sc+";-fx-font-family:'Courier New';-fx-font-weight:bold;");
        inf.getChildren().addAll(nL,cL,sL);card.getChildren().addAll(ph,inf);return card;
    }

    private void drawSuspectPhoto(GraphicsContext gc, String col, int v) {
        gc.setFill(Color.web(BG_DARK));gc.fillRect(0,0,155,100);
        // Paper background tint
        gc.setFill(Color.web("#c8b878",0.05));gc.fillRect(0,0,155,100);
        // Head silhouette
        gc.setFill(Color.web(col,0.30));gc.fillOval(50,8,55,52);
        // Body silhouette
        gc.setFill(Color.web(col,0.18));gc.fillRect(28,58,99,48);
        // Eyes
        gc.setFill(Color.web(col,0.85));gc.fillOval(65,26,8,5);gc.fillOval(83,26,8,5);
        // Amber stripe on left
        gc.setFill(Color.web(AMBER,0.6));gc.fillRect(0,0,4,100);
        // Scanlines over photo
        gc.setFill(Color.web("#000000",0.07));
        for(int y=0;y<100;y+=3)gc.fillRect(0,y,155,1);
        // Case stamp
        gc.setFont(Font.font("Courier New",7));
        gc.setFill(Color.web(PAPER_DK,0.5));
        gc.fillText("FILE #"+String.format("%03d",v),6,96);
    }

    private VBox evCard(String icon, String type, String desc, String status, String col) {
        VBox card=new VBox(0);card.setPrefWidth(148);
        card.setStyle("-fx-background-color:"+BG_CARD+";-fx-border-color:"+col+";-fx-border-width:1;-fx-background-radius:3;-fx-border-radius:3;");
        card.setCursor(javafx.scene.Cursor.HAND);
        StackPane iconPane=new StackPane();iconPane.setPrefHeight(68);iconPane.setStyle("-fx-background-color:"+BG_DARK+";");
        Label iconL=new Label(icon);iconL.setStyle("-fx-font-size:26px;-fx-effect:dropshadow(gaussian,"+col+",14,0.4,0,0);");
        iconPane.getChildren().add(iconL);
        VBox inf=new VBox(3);inf.setPadding(new Insets(7,10,10,10));inf.setStyle("-fx-background-color:#0e0c08;");
        Label tL=new Label(type);tL.setStyle("-fx-font-size:11px;-fx-font-weight:bold;-fx-text-fill:"+col+";-fx-font-family:'Courier New';");
        Label dL=new Label(desc);dL.setStyle("-fx-font-size:10px;-fx-text-fill:"+TEXT_DIM+";-fx-font-family:'Courier New';");dL.setWrapText(true);
        String sc="VERIFIED".equals(status)?NEON_GRN:"REJECTED".equals(status)?BLOOD_RED:AMBER;
        Label sL=new Label("● "+status);sL.setStyle("-fx-font-size:9px;-fx-text-fill:"+sc+";-fx-font-family:'Courier New';");
        inf.getChildren().addAll(tL,dL,sL);card.getChildren().addAll(iconPane,inf);return card;
    }

    private VBox caseCard(String caseNum, String title, String severity, String status) {
        String col=severity.equals("HIGH")?BLOOD_RED:severity.equals("MEDIUM")?AMBER:NEON_GRN;
        String sc=status.equals("OPEN")?NEON_GRN:status.equals("COLD")?CYAN:"#555";
        VBox card=new VBox(0);card.setPrefWidth(200);
        card.setStyle("-fx-background-color:#0f0e0a;-fx-border-color:"+col+" #1a1408 #1a1408 "+col+";-fx-border-width:1 1 1 3;-fx-background-radius:3;-fx-border-radius:3;-fx-effect:dropshadow(gaussian,rgba(0,0,0,.8),14,0,0,4);");
        card.setCursor(javafx.scene.Cursor.HAND);
        HBox strip=new HBox();strip.setPrefHeight(4);strip.setStyle("-fx-background-color:"+col+";");
        VBox body=new VBox(4);body.setPadding(new Insets(10,12,12,12));body.setStyle("-fx-background-color:#0d0c08;");
        Label nL=new Label(caseNum);nL.setStyle("-fx-font-size:9px;-fx-text-fill:"+TEXT_DIM+";-fx-font-family:'Courier New';");
        Label tL=new Label(title);tL.setStyle("-fx-font-size:12px;-fx-font-weight:bold;-fx-text-fill:"+PAPER+";-fx-font-family:'Courier New';");tL.setWrapText(true);
        Label sevL=new Label(severity);sevL.setStyle("-fx-background-color:"+col+";-fx-text-fill:#fff;-fx-font-size:9px;-fx-padding:2 6;-fx-background-radius:2;-fx-font-family:'Courier New';");
        Label stL=new Label("● "+status);stL.setStyle("-fx-font-size:10px;-fx-text-fill:"+sc+";-fx-font-family:'Courier New';");
        body.getChildren().addAll(nL,tL,new HBox(6,sevL,stL));
        card.getChildren().addAll(strip,body);return card;
    }

    // ══════════════════════════════════════════════════════════════════
    //  UI HELPERS
    // ══════════════════════════════════════════════════════════════════
    private void capture(Runnable r){
        java.io.PrintStream old=System.out;
        java.io.ByteArrayOutputStream buf=new java.io.ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(buf));
        try{r.run();}catch(Exception ex){System.setOut(old);if(outputArea!=null)outputArea.appendText("◀ ERROR: "+ex.getMessage()+"\n");return;}
        System.setOut(old);
        String txt=buf.toString();
        if(outputArea!=null)outputArea.appendText(txt.isEmpty()?"  [NO OUTPUT]\n":txt+"\n");
        if(statusLabel!=null){statusLabel.setText("● OPERATION COMPLETE");statusLabel.setStyle("-fx-text-fill:"+NEON_GRN+";-fx-font-size:11px;-fx-font-family:'Courier New';");}
        refreshDashboard();
    }

    private String inpStyle(){return"-fx-background-color:"+BG_INPUT+";-fx-text-fill:"+PAPER+";-fx-border-color:"+SEPIA+" "+TEXT_DIM+" "+TEXT_DIM+" "+TEXT_DIM+";-fx-border-width:0 0 0 2;-fx-background-radius:2;-fx-border-radius:2;-fx-prompt-text-fill:#2a2010;-fx-padding:11 14;-fx-font-family:'Courier New';-fx-font-size:13px;";}
    private Stage modStage(String title,double w,double h){Stage s=new Stage();s.setTitle(title);s.initModality(Modality.NONE);s.initOwner(primaryStage);s.setResizable(true);return s;}
    private VBox wrap(javafx.scene.Node n){VBox v=new VBox(n);v.setStyle("-fx-background-color:"+BG_CARD+";");VBox.setVgrow(n,Priority.ALWAYS);return v;}
    private TextField inp(String p){TextField f=new TextField();f.setPromptText(p);f.setStyle(inpStyle());return f;}
    private ComboBox<String> combo(String...items){ComboBox<String> c=new ComboBox<>(FXCollections.observableArrayList(items));c.setValue(items[0]);c.setMaxWidth(Double.MAX_VALUE);c.setStyle("-fx-background-color:"+BG_INPUT+";-fx-text-fill:"+PAPER+";-fx-border-color:"+SEPIA+";-fx-border-radius:2;-fx-background-radius:2;");return c;}
    private Button mBtn(String text,String col){Button b=new Button(text);b.setStyle("-fx-background-color:"+col+";-fx-text-fill:#0d0b08;-fx-font-weight:bold;-fx-padding:8 14;-fx-background-radius:2;-fx-cursor:hand;-fx-font-family:'Courier New';-fx-font-size:11px;");return b;}
    private Button sideBtn(String text){Button b=new Button(text);b.setMaxWidth(Double.MAX_VALUE);b.setAlignment(Pos.CENTER_LEFT);b.setStyle("-fx-background-color:transparent;-fx-text-fill:"+TEXT_DIM+";-fx-font-size:12px;-fx-padding:8 10;-fx-background-radius:2;-fx-cursor:hand;-fx-font-family:'Courier New';");b.setOnMouseEntered(ev->b.setStyle(b.getStyle().replace("transparent","#1a1408").replace(TEXT_DIM,AMBER)));b.setOnMouseExited(ev->b.setStyle(b.getStyle().replace("#1a1408","transparent").replace(AMBER,TEXT_DIM)));return b;}
    private Button dashBtn(String text,String col){Button b=new Button(text);b.setStyle("-fx-background-color:"+col+"33;-fx-text-fill:"+PAPER+";-fx-border-color:"+col+";-fx-border-width:1;-fx-border-radius:2;-fx-padding:8 16;-fx-background-radius:2;-fx-cursor:hand;-fx-font-family:'Courier New';-fx-font-size:11px;");b.setOnMouseEntered(e->b.setStyle(b.getStyle().replace(col+"33",col+"88")));b.setOnMouseExited(e->b.setStyle(b.getStyle().replace(col+"88",col+"33")));return b;}
    private Label styledLabel(String t,int sz,String col){Label l=new Label(t);l.setStyle("-fx-font-size:"+sz+"px;-fx-text-fill:"+col+";-fx-font-family:'Courier New';");l.setAlignment(Pos.CENTER);return l;}
    private Label secLbl(String t){Label l=new Label(t);l.setStyle("-fx-text-fill:"+AMBER_BR+";-fx-font-size:12px;-fx-font-weight:bold;-fx-font-family:'Courier New';-fx-padding:2 0 4 0;");return l;}
    private Label lbl(String t){Label l=new Label(t);l.setStyle("-fx-text-fill:"+TEXT_DIM+";-fx-font-size:10px;-fx-font-weight:bold;-fx-padding:4 0 2 0;-fx-font-family:'Courier New';");return l;}
    private Label navLbl(String t){Label l=new Label(t);l.setStyle("-fx-text-fill:#2a2010;-fx-font-size:10px;-fx-font-weight:bold;-fx-letter-spacing:2px;-fx-padding:4 0 8 2;-fx-font-family:'Courier New';");return l;}
    private Label fb(){Label l=new Label();l.setStyle("-fx-font-size:11px;-fx-font-family:'Courier New';");l.setVisible(false);l.setMinHeight(14);return l;}
    private void setFB(Label l,String msg,boolean ok){l.setText(ok?"▶ "+msg:"◀ "+msg);l.setStyle("-fx-font-size:11px;-fx-font-family:'Courier New';-fx-text-fill:"+(ok?NEON_GRN:BLOOD_RED)+";");l.setVisible(true);}
    private Label numLbl(String col){Label l=new Label("0");l.setStyle("-fx-font-size:30px;-fx-font-weight:bold;-fx-text-fill:"+col+";-fx-font-family:'Courier New';");return l;}
    private VBox statCard(String label,Label num,String col){VBox c=new VBox(4,num,new Label(label){{setStyle("-fx-font-size:10px;-fx-text-fill:"+TEXT_DIM+";-fx-font-family:'Courier New';-fx-letter-spacing:2px;");}});c.setPadding(new Insets(14,18,14,18));c.setAlignment(Pos.CENTER);c.setPrefWidth(135);c.setStyle("-fx-background-color:"+BG_CARD+";-fx-border-color:"+col+" transparent transparent transparent;-fx-border-width:3 0 0 0;-fx-background-radius:3;-fx-border-radius:3;-fx-effect:dropshadow(gaussian,"+col+",12,0.15,0,0);");HBox.setHgrow(c,Priority.ALWAYS);return c;}
    private Label emptyLbl(String t){Label l=new Label("  "+t);l.setStyle("-fx-text-fill:#2a2010;-fx-font-family:'Courier New';-fx-font-size:12px;-fx-padding:20;");return l;}
    private Tab dTab(String t){Tab tab=new Tab(t);tab.setStyle("-fx-background-color:"+BG_CARD+";");return tab;}
    private void styleTP(TabPane tp){tp.setStyle("-fx-background-color:"+BG_CARD+";-fx-tab-min-width:90px;-fx-focus-color:transparent;-fx-faint-focus-color:transparent;-fx-border-color:"+SEPIA+";");}
    private void clr(TextField...fields){for(TextField f:fields)f.clear();}
    private VBox form(String[] labels,Control[] fields,Button btn,Label fb){
        VBox box=new VBox(6);box.setPadding(new Insets(14));box.setStyle("-fx-background-color:"+BG_CARD+";");
        for(int i=0;i<labels.length;i++)box.getChildren().addAll(lbl(labels[i]),fields[i]);
        btn.setMaxWidth(Double.MAX_VALUE);box.getChildren().addAll(btn,fb);
        ScrollPane sp=new ScrollPane(box);sp.setFitToWidth(true);sp.setStyle("-fx-background-color:"+BG_CARD+";-fx-background:transparent;");
        VBox w=new VBox(sp);VBox.setVgrow(sp,Priority.ALWAYS);return w;
    }

    public static void main(String[] args){launch(args);}
}