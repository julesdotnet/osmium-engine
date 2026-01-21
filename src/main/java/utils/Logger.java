package utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
	
	private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
	public static void log(String msg) {
		String className = Thread.currentThread().getStackTrace()[2].getClassName();
		String timestamp = LocalDateTime.now().format(formatter);
		
		System.out.println("[" + timestamp + "] [" + className + "]: " + msg);
	}
}
