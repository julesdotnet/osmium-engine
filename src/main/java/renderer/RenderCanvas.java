package renderer;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferStrategy;
import java.util.ArrayList;

import scene.*;
import utils.Logger;

public class RenderCanvas extends Canvas implements Runnable {
    private static final long serialVersionUID = 1L;
    private Thread renderThread;
    private boolean running = true;
    
	private ObjectLoader objLoader = new ObjectLoader();
	
	GeoBody sixSeven;

    public RenderCanvas() {
        setBackground(Color.WHITE);
        setIgnoreRepaint(true);
        
        ArrayList<Point> points = new ArrayList<>();
        points.add(new Point(-1f, -1f, 6f, 0, 0));
        points.add(new Point(1f, -1f, 6, 1, 0));
        points.add(new Point(1f, 1f, 6, 1, 1));
        points.add(new Point(-1f, 1f, 6, 0, 1));
        
        points.add(new Point(-1f, -1f, 8, 0, 0));
        points.add(new Point(1f, -1f, 8, 1, 0));
        points.add(new Point(1f, 1f, 8, 1, 1));
        points.add(new Point(-1, 1f, 8, 0, 1));
        
        ArrayList<Face> faceList = new ArrayList<>();

     // Front face (z=3)
     faceList.add(new Face(0, 1, 2, 1,0, 0,1, 1,1));
     faceList.add(new Face(0, 2, 3, 0,0, 1,1, 0,1));

     // Back face (z=5)
     faceList.add(new Face(4, 6, 5, 1,0, 0,1, 1,1));
     faceList.add(new Face(4, 7, 6,1,0, 1,1, 0,1));

     // Left face (x=-1)
     faceList.add(new Face(0, 3, 7, 1,0, 0,1, 1,1));
     faceList.add(new Face(0, 7, 4, 1,0, 1,1, 0,1));

     // Right face (x=1)
     faceList.add(new Face(1, 5, 6, 1,0, 0,1, 1,1));
     faceList.add(new Face(1, 6, 2, 1,0, 1,1, 0,1));

     // Top face (y=1)
     faceList.add(new Face(3, 2, 6, 1,0, 0,1, 1,1));
     faceList.add(new Face(3, 6, 7, 1,0, 1,1, 0,1));

     // Bottom face (y=-1)
     faceList.add(new Face(0, 4, 5, 1,0, 0,1, 1,1));
     faceList.add(new Face(0, 5, 1, 1,0, 1,1, 0,1));


        try {
			sixSeven = new GeoBody(points);
			sixSeven.setFaceList(faceList.toArray(new Face[0]));
		} catch (Exception e) {
			e.printStackTrace();
		}
        sixSeven.setScreenSpacePoints();

        renderThread = new Thread(this);
        renderThread.start();
    }

    private void update() {
        Rasterizer.getInstance().wipeRaster();
        sixSeven.rotateY(0.01f);
        Rasterizer.getInstance().rasterize(
            sixSeven.getScreenSpaceVertexList(),
            sixSeven.getFaceList()
        );
    }

    @Override
    public void run() {
        while (!isDisplayable()) {
            try { Thread.sleep(10); } catch (InterruptedException e) {}
        }

        createBufferStrategy(3);
        BufferStrategy bs = getBufferStrategy();

        final int FPS = 100;
        final double nsPerFrame = 1_000_000_000.0 / FPS;

        while (running) {
            long now = System.nanoTime();
            

            update(); // update logic + rasterize

            // Draw back buffer to screen
            do {
                do {
                    Graphics g = bs.getDrawGraphics();
                    g.drawRect(0, 0, Rasterizer.getInstance().getRaster().getWidth(), Rasterizer.getInstance().getRaster().getHeight());
                    g.drawImage(Rasterizer.getInstance().getRaster(), 0, 0, null);
               
                    g.dispose();
                    
                } while (bs.contentsRestored());
                bs.show();
            } while (bs.contentsLost());

            long frameEnd = System.nanoTime();
            long sleepNs = (long)(nsPerFrame - (frameEnd - now));
            if (sleepNs > 0) {
                try {
                    Thread.sleep(sleepNs / 1_000_000, (int)(sleepNs % 1_000_000));
                } catch (InterruptedException e) { e.printStackTrace(); }
            }
        }
    }
   
    public void stop() {
        running = false;
    }
}
