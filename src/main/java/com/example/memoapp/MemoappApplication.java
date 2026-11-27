package com.example.memoapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MemoappApplication {

	public static void main(String[] args) {
		// 起動時にデータベースへ接続できないことがあります（回線の一時的な不調など）。
		// その場合はアプリを終了させず、少し待ってから起動をやり直します。
		// 2026-11-27 の障害（起動時の接続タイムアウトで終了）の対策です。
		int maxAttempts = 6;
		for (int attempt = 1; ; attempt++) {
			try {
				SpringApplication.run(MemoappApplication.class, args);
				return;
			} catch (Exception e) {
				if (attempt >= maxAttempts || !isDatabaseConnectionFailure(e)) {
					throw e;
				}
				System.err.println("データベースに接続できなかったため、15秒後に再試行します（"
						+ attempt + "回目／最大" + maxAttempts + "回）");
				try {
					Thread.sleep(15000);
				} catch (InterruptedException ie) {
					Thread.currentThread().interrupt();
					throw e;
				}
			}
		}
	}

	// 例外の原因をたどり、データベース接続の失敗かどうかを判定します。
	private static boolean isDatabaseConnectionFailure(Throwable e) {
		while (e != null) {
			String name = e.getClass().getName();
			String message = String.valueOf(e.getMessage());
			if (name.contains("CommunicationsException")
					|| name.contains("JDBCConnectionException")
					|| message.contains("Communications link failure")) {
				return true;
			}
			e = e.getCause();
		}
		return false;
	}

}
