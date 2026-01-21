package renderer;

import java.awt.Color;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import main.Display;
import scene.Face;
import scene.GeoBody;
import utils.Logger;

class Rasterizer {
	/*
	public static float[] createPerspective(float fov, float aspect, float near, float far) {
		float f = (float) (1.0 / Math.tan(Math.toRadians(fov) / 2));
		float[] m = new float[16];
		
		//column 1
		m[0] = f / aspect;
		m[1] = 0;
		m[1] = 0;
		m[1] = 0;
		
		//column 2
		m[4] = 0;
		m[5] = f;
		m[6] = 0;
		m[7] = 0;
		
		//column 3
		m[8] = 0;
		m[9] = 0;
		m[10] = (far+near)/(near-far);
		m[11] = 0;
		
		//column 4
		m[12] = 0;
		m[12] = 0;
		m[12] = (2*far*near)/(near-far);
		m[12] = 0;
		return m;
	}
	
	public static float[] createView(float camX, float camY, float camZ) {
		float[] m = new float[16];
		
		//column 1
		m[0] = 1;
		m[1] = 0;
		m[2] = 0;
		m[3] = 0;
	
		m[4] = 0;
		m[5] = 1;
		m[6] = 0;
		m[7] = 0;
		
		m[8] = 0;
		m[9] = 0;
		m[10] = 1;
		m[11] = 0;
		
		m[12] = -camX;
		m[13] = -camY;
		m[14] = -camZ;
		m[15] = 1;
		
		
		return m;
	}
	
	public static float[] createModel(float tx, float ty, float tz,
										float rx, float ry, float rz,
										float sx, float sy, float sz) {
		float[] m = new float[16];
		//column 1
		m[0] = sx;
		m[1] = 0;
		m[2] = 0;
		m[3] = 0;
	
		m[4] = 0;
		m[5] = sy;
		m[6] = 0;
		m[7] = 0;
		
		m[8] = 0;
		m[9] = 0;
		m[10] = sz;
		m[11] = 0;
		
		m[12] = tx;
		m[13] = ty;
		m[14] = tz;
		m[15] = 1;
		
		return m;
	}
	*/

    private BufferedImage image;
    private int[] pixels;
    private float[] zBuffer;
    private int width, height;

    private static Rasterizer instance;
    
    private Color bgColor = Color.WHITE;

    private Rasterizer() {
        wipeRaster();
    }

    public static Rasterizer getInstance() {
        if (instance == null)
            instance = new Rasterizer();
        return instance;
    }

    /** Clear raster and z-buffer */

    public void wipeRaster() {
        if (image == null) {
            image = new BufferedImage(Display.DEFAULT_SIZE.width,
                    Display.DEFAULT_SIZE.height,
                    BufferedImage.TYPE_INT_ARGB);
            pixels = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
        }

        width = image.getWidth();
        height = image.getHeight();

        // Clear pixels to black
        for (int i = 0; i < pixels.length; i++) pixels[i] = bgColor.getRGB();

        // Initialize zBuffer
        if (zBuffer == null || zBuffer.length != pixels.length)
            zBuffer = new float[pixels.length];
        for (int i = 0; i < zBuffer.length; i++) zBuffer[i] = Float.NEGATIVE_INFINITY;
    }

    /** Rasterize faces using multiple threads */

    public void rasterize(ArrayList<ScreenPoint> screenPoints, ArrayList<Face> faces) {
        long before = System.nanoTime();

        int numThreads = 10; //Runtime.getRuntime().availableProcessors();
        //Logger.log("threads: " + numThreads);
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);

        int bandHeight = (height + numThreads - 1) / numThreads;

        for (int t = 0; t < numThreads; t++) {
            final int yStart = t * bandHeight;
            final int yEnd = Math.min(height, (t + 1) * bandHeight);

            executor.submit(() -> {
                for (Face face : faces) {
                    rasterizeFaceBand(face, screenPoints, yStart, yEnd);
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        long after = System.nanoTime();
        int deltaTime = (int)((after - before)/1_000_000);
        if(deltaTime > 0) {
        	Logger.log("FPS: " + (1000 / deltaTime));
        } else Logger.log("FPS: 0");
         
    }

    /** Rasterizes a single face for a horizontal band of rows */

    private void rasterizeFaceBand(Face face, ArrayList<ScreenPoint> screenPoints, int yStart, int yEnd) {
        ScreenPoint s1 = screenPoints.get(face.getVertices()[0]);
        ScreenPoint s2 = screenPoints.get(face.getVertices()[1]);
        ScreenPoint s3 = screenPoints.get(face.getVertices()[2]);

        // Ensure CCW
        if (!isCCW(s1, s2, s3)) {
            ScreenPoint tmp = s2;
            s2 = s3;
            s3 = tmp;
        }

        Rectangle bb = getBoundingBox(s1, s2, s3);
        int minX = Math.max(0, bb.x);
        int maxX = Math.min(width, bb.x + bb.width);
        int minY = Math.max(yStart, bb.y);
        int maxYClip = Math.min(yEnd, bb.y + bb.height);

        float area = edge(s1, s2, s3.getX(), s3.getY());
        if (area == 0) return;

        // UVs
        float u1, v1, u2, v2, u3, v3;
        if (face.hasPerFaceUVs()) {
            u1 = face.getU1(); v1 = face.getV1();
            u2 = face.getU2(); v2 = face.getV2();
            u3 = face.getU3(); v3 = face.getV3();
        } else {
            u1 = s1.getU(); v1 = s1.getV();
            u2 = s2.getU(); v2 = s2.getV();
            u3 = s3.getU(); v3 = s3.getV();
        }

        // Texture
        BufferedImage texImg = null;
        int texW = 0, texH = 0;
        int[] texPixels = null;
        Texture tex = face.getTexture();
        if (tex == null) tex = GeoBody.defaultTexture;
        if (tex != null) {
            texImg = tex.getTexture();
            texW = texImg.getWidth();
            texH = texImg.getHeight();
            if (texImg.getType() == BufferedImage.TYPE_INT_ARGB || texImg.getType() == BufferedImage.TYPE_INT_RGB) {
                try { texPixels = ((DataBufferInt) texImg.getRaster().getDataBuffer()).getData(); }
                catch (ClassCastException ignored) {}
            }
        }

        int faceColor = face.getColor().getRGB();

        // Precompute 1/W and UV/W
        float invW1 = 1f / s1.getW(), invW2 = 1f / s2.getW(), invW3 = 1f / s3.getW();
        float u1OverW = u1 * invW1, u2OverW = u2 * invW2, u3OverW = u3 * invW3;
        float v1OverW = v1 * invW1, v2OverW = v2 * invW2, v3OverW = v3 * invW3;

        for (int y = minY; y < maxYClip; y++) {
            float py = y + 0.5f;
            for (int x = minX; x < maxX; x++) {
                float px = x + 0.5f;

                // Barycentric coordinates
                float w0 = edge(s2, s3, px, py);
                float w1 = edge(s3, s1, px, py);
                float w2 = edge(s1, s2, px, py);

                boolean inside = (w0 >= 0 && w1 >= 0 && w2 >= 0) || (w0 <= 0 && w1 <= 0 && w2 <= 0);
                if (!inside) continue;

                float lambda0 = w0 / area;
                float lambda1 = w1 / area;
                float lambda2 = w2 / area;

                // Depth
                float depth = lambda0 * s1.getZ() + lambda1 * s2.getZ() + lambda2 * s3.getZ();
                int index = y * width + x;
                if (depth <= zBuffer[index]) continue;

                // Perspective-correct UV
                float oneOverW = lambda0 * invW1 + lambda1 * invW2 + lambda2 * invW3;
                float uOverW = lambda0 * u1OverW + lambda1 * u2OverW + lambda2 * u3OverW;
                float vOverW = lambda0 * v1OverW + lambda1 * v2OverW + lambda2 * v3OverW;
                float u = uOverW / oneOverW;
                float v = vOverW / oneOverW;

                int tColor = faceColor;
                if (texImg != null) {
                    int tx = Math.min(texW - 1, Math.max(0, (int)(u * texW)));
                    int ty = Math.min(texH - 1, Math.max(0, (int)(v * texH)));
                    tColor = (texPixels != null) ? texPixels[ty * texW + tx] : texImg.getRGB(tx, ty);
                }

                zBuffer[index] = depth;
                pixels[index] = tColor;
            }
        }
    }

    /** Returns bounding box of 3 points */
    private Rectangle getBoundingBox(ScreenPoint s1, ScreenPoint s2, ScreenPoint s3) {
        int left = Math.min(s1.getX(), Math.min(s2.getX(), s3.getX()));
        int right = Math.max(s1.getX(), Math.max(s2.getX(), s3.getX()));
        int top = Math.min(s1.getY(), Math.min(s2.getY(), s3.getY()));
        int bottom = Math.max(s1.getY(), Math.max(s2.getY(), s3.getY()));
        return new Rectangle(left, top, Math.max(1, right-left), Math.max(1, bottom-top));
    }

    /** Edge function: >0 if point is on left side of line a->b */
    private float edge(ScreenPoint a, ScreenPoint b, float px, float py) {
        return (px - a.getX()) * (b.getY() - a.getY()) - (py - a.getY()) * (b.getX() - a.getX());
    }

    /** Checks if triangle is counter-clockwise */

    private boolean isCCW(ScreenPoint a, ScreenPoint b, ScreenPoint c) {
        return (b.getX()-a.getX())*(c.getY()-a.getY()) - (b.getY()-a.getY())*(c.getX()-a.getX()) > 0;
    }

    /** Returns raster image */

    public BufferedImage getRaster() {
        return image;
    }

}
