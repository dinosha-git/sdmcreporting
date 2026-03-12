package com.leco.sdmc.service;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.leco.sdmc.util.AMIConstants;

import org.json.JSONObject;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.OkHttpClient.Builder;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;

@Service
@Component
public class TokenService {
	
	private static final Logger LOG = LoggerFactory.getLogger(TokenService.class);

	private final String token_url =AMIConstants.amiURL+"/token";
	
	OkHttpClient client = getUnsafeOkHttpClient()
			.newBuilder()
			.connectTimeout(240, TimeUnit.SECONDS)
	        .writeTimeout(240, TimeUnit.SECONDS)
	        .readTimeout(240, TimeUnit.SECONDS)
	        .retryOnConnectionFailure(true)
	        .build();
	
	
	//Function to generate new access token
	public String fetchAccessToken() {
		
		String accessToken = null;
		String originalInput = AMIConstants.client_id + ":" + AMIConstants.client_secret;
		String encodedString = Base64.getEncoder().encodeToString(originalInput.getBytes());

		RequestBody body = new FormBody.Builder()
				.add("grant_type", "refresh_token")
				.add("refresh_token", AMIConstants.refresh_token)
	            .build();
	    
		Request request = new Request.Builder().url(token_url).method("POST", body)
				.addHeader("Authorization", "Basic " + encodedString)
				.addHeader("Content-Type", "application/x-www-form-urlencoded")
				.build();	     
		try {
			
			Response response = client.newCall(request).execute();
			
			if (response.code()==200){
				String jsonString = response.body().string();

				JSONObject jsonObject = new JSONObject(jsonString); 
				accessToken=jsonObject.getString("access_token");
				
				response.close();
				LOG.info("New Access Token feteched");
			}else {
				LOG.error("Error in fetching new access token with http status {}",response.code());
			}
			
		} catch (Exception e) {
			LOG.error("Error in fetching new access token with error {}",e.toString());
		}
		return accessToken;
	}	

	
	private static OkHttpClient getUnsafeOkHttpClient() {
		try {
			final TrustManager[] trustAllCerts = new TrustManager[] { new X509TrustManager() {
				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] chain, String authType)
						throws CertificateException {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] chain, String authType)
						throws CertificateException {
				}

				@Override
				public java.security.cert.X509Certificate[] getAcceptedIssuers() {
					return new X509Certificate[0];
				}
			} };
			
			final SSLContext sslContext = SSLContext.getInstance("SSL");
			sslContext.init(null, trustAllCerts, new java.security.SecureRandom());

			final SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();

			return new OkHttpClient.Builder().sslSocketFactory(sslSocketFactory, (X509TrustManager) trustAllCerts[0])
					.hostnameVerifier(new HostnameVerifier() {
						@Override
						public boolean verify(String hostname, SSLSession session) {
							return true;
						}
					}).build();

		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	private static final TrustManager[] trustAllCerts = new TrustManager[] { new X509TrustManager() {
		@Override
		public void checkClientTrusted(java.security.cert.X509Certificate[] chain, String authType)
				throws CertificateException {
		}

		@Override
		public void checkServerTrusted(java.security.cert.X509Certificate[] chain, String authType)
				throws CertificateException {
		}

		@Override
		public java.security.cert.X509Certificate[] getAcceptedIssuers() {
			return new java.security.cert.X509Certificate[] {};
		}
	} };
	private static final SSLContext trustAllSslContext;
	static {
		try {
			trustAllSslContext = SSLContext.getInstance("SSL");
			trustAllSslContext.init(null, trustAllCerts, new java.security.SecureRandom());
		} catch (NoSuchAlgorithmException | KeyManagementException e) {
			throw new RuntimeException(e);
		}
	}
	private static final SSLSocketFactory trustAllSslSocketFactory = trustAllSslContext.getSocketFactory();

	public static OkHttpClient trustAllSslClient(OkHttpClient client) {
		Builder builder = client.newBuilder();
		builder.sslSocketFactory(trustAllSslSocketFactory, (X509TrustManager) trustAllCerts[0]);
		builder.hostnameVerifier(new HostnameVerifier() {
			@Override
			public boolean verify(String hostname, SSLSession session) {
				return true;
			}
		});
		return builder.build();
	}
	
}