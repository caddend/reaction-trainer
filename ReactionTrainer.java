import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class ReactionTrainer extends JPanel implements MouseListener, ActionListener {
    private static final int W=600,H=500,S=60,L=2000;
    private javax.swing.Timer gt,at; private Random r; private java.util.List<Particle> p;
    private Target t; private long ts; private boolean act;
    private java.util.List<Long> st; private int tc; private double ar;
    
    public ReactionTrainer(){
        setPreferredSize(new Dimension(W,H)); setBackground(new Color(20,20,30));
        setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR)); r=new Random();
        p=new ArrayList<>(); st=new ArrayList<>(); gt=new javax.swing.Timer(16,this);
        at=new javax.swing.Timer(20,e->updateP()); startNewRound(); gt.start(); addMouseListener(this);
    }
    
    private void startNewRound(){ t=new Target(); t.x=r.nextInt(W-S); t.y=r.nextInt(H-S); ts=System.currentTimeMillis(); act=true; }
    private void createExplosion(int x,int y){ for(int i=0;i<20;i++) p.add(new Particle(x,y)); }
    private void updateP(){ for(Iterator<Particle>it=p.iterator();it.hasNext();){ Particle pt=it.next(); pt.u(); if(pt.l<=0)it.remove(); } repaint(); }
    
    @Override public void mousePressed(MouseEvent e){
        if(!act) return; int mx=e.getX(),my=e.getY();
        if(mx>=t.x&&mx<=t.x+S&&my>=t.y&&my<=t.y+S){
            long rt=System.currentTimeMillis()-ts; st.add(rt); tc++; ar=st.stream().mapToLong(Long::longValue).average().orElse(0);
            createExplosion((int)t.x+S/2,(int)t.y+S/2); act=false; at.start();
            new javax.swing.Timer(500,ev->{ startNewRound(); ((javax.swing.Timer)ev.getSource()).stop(); }).start();
        }
    }
    
    @Override public void actionPerformed(ActionEvent e){
        if(gt==e.getSource()&&act&&System.currentTimeMillis()-ts>L){ act=false; startNewRound(); } repaint();
    }
    
    @Override protected void paintComponent(Graphics g){
        super.paintComponent(g); Graphics2D g2=(Graphics2D)g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        if(act){ long el=System.currentTimeMillis()-ts; double pr=Math.min(el/(double)L,1);
            int rr=(int)(255*pr),gr=(int)(255*(1-pr)); g2.setColor(new Color(rr,gr,0));
            g2.fillOval((int)t.x,(int)t.y,S,S); g2.setColor(Color.WHITE); g2.drawOval((int)t.x,(int)t.y,S,S); }
        for(Particle pt:p) pt.d(g2);
        g2.setColor(Color.WHITE); g2.setFont(new Font("Arial",Font.BOLD,14));
        int y=25; g2.drawString("Кликов: "+tc+"  Среднее: "+String.format("%.0f",ar)+" мс",10,y);
        g2.drawString("Цель: "+(act?"Кликайте!":"Новая..."),10,y+20);
    }
    
    @Override public void mouseClicked(MouseEvent e){}
    @Override public void mouseReleased(MouseEvent e){}
    @Override public void mouseEntered(MouseEvent e){}
    @Override public void mouseExited(MouseEvent e){}
    
    private class Target{ double x,y; }
    
    private class Particle{
        int x,y,vx,vy,l=30; Color c;
        Particle(int x,int y){ this.x=x; this.y=y; vx=r.nextInt(6)-3; vy=r.nextInt(6)-3; c=new Color(255,r.nextInt(100),0); }
        void u(){ x+=vx; y+=vy; l--; }
        void d(Graphics2D g2){ g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),l*8)); g2.fillOval(x-3,y-3,6,6); }
    }
    
    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{
            JFrame f=new JFrame("Тренажёр реакции"); f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setResizable(false); f.add(new ReactionTrainer()); f.pack(); f.setLocationRelativeTo(null); f.setVisible(true);
        });
    }
}
