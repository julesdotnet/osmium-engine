package main;

import org.lwjgl.opengl.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;

public class DisplayWindow {
	private static long window;
    public static final int width = 800;
    public static final int height = 600;
	
	public static void init() {
		if (!glfwInit()) {
			throw new IllegalStateException("GLFW init failed");
		}
		glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
		glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
		
		window = glfwCreateWindow(width, height, "Osmium Engine | v0.0.1", 0, 0);
		if (window == 0) {
		    throw new RuntimeException("Failed to create GLFW window");
		}
		glfwMakeContextCurrent(window);
		glfwSwapInterval(1);
		glfwShowWindow(window);
		
		GL.createCapabilities();
		glEnable(GL_DEPTH_TEST);
		
	}

	public static void main(String[] args) {
        init();

        while (!glfwWindowShouldClose(window)) {
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

            glfwSwapBuffers(window);
            glfwPollEvents();
        }

        glfwDestroyWindow(window);
        glfwTerminate();
    }
}
