package scene;

import java.util.ArrayList;

public class TestBody extends GeoBody {

    public TestBody() {
        super(setVertices());

        setFaceList(new Face[] {
        		// FRONT (+Z)
        		//new Face(0, 1, 2,  0,1,  1,1,  1,0),
        		new Face(0, 1, 2,  1,1,  0,0,  0,1),
        		new Face(0, 2, 3,  1,1,  1,0,  0,0),

        		// BACK (-Z)
        		new Face(5, 4, 7,  1,1,  0,0,  0,1),
        		new Face(5, 7, 6,  1,1,  1,0,  0,0),

        		// RIGHT (+X)
        		new Face(1, 5, 6,  1,1,  0,0,  0,1),
        		new Face(1, 6, 2,  1,1,  1,0,  0,0),

        		// LEFT (-X)
        		new Face(4, 0, 3,  1,1,  0,0,  0,1),
        		new Face(4, 3, 7,  1,1,  1,0,  0,0),

        		// TOP (+Y)
        		new Face(3, 2, 6,  1,1,  0,0,  0,1),
        		new Face(3, 6, 7,  1,1,  1,0,  0,0),

        		// BOTTOM (-Y)
        		new Face(4, 5, 1,  1,1,  0,0,  0,1),
        		new Face(4, 1, 0,  1,1,  1,0,  0,0)

        });
    }

    private static ArrayList<Point> setVertices() {
        ArrayList<Point> vertices = new ArrayList<>();
        vertices.add(new Point(-1, -1, 5, 0, 0)); //0
        vertices.add(new Point( 1, -1, 5, 0, 0)); //1
        vertices.add(new Point( 1,  1, 5, 0, 0)); //2
        vertices.add(new Point(-1,  1, 5, 0, 0)); //3

        vertices.add(new Point(-1, -1, 7, 0, 0)); //4
        vertices.add(new Point( 1, -1, 7, 0, 0)); //5
        vertices.add(new Point( 1,  1, 7, 0, 0)); //6
        vertices.add(new Point(-1,  1, 7, 0, 0)); //7

        return vertices;
    }
}
