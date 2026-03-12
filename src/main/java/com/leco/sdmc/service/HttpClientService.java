package com.leco.sdmc.service;

import java.io.IOException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import okhttp3.ConnectionPool;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.OkHttpClient.Builder;

@Service
@Component
public class HttpClientService {
	
	private static final Logger LOG = LoggerFactory.getLogger(HttpClientService.class);
	
	private final TokenService accessTokenService;

	@Autowired
	public HttpClientService(TokenService accessTokenService) {
		this.accessTokenService = accessTokenService;
	}
	
	String newAccessToken;
	
	public String getNewAccessToken() {
		return newAccessToken;
	}

	public void setNewAccessToken(String newAccessToken) {
		this.newAccessToken = newAccessToken;
	}

	OkHttpClient client = getUnsafeOkHttpClient()
			.newBuilder()
			.addInterceptor(new Interceptor() {
				@Override
				public Response intercept(Interceptor.Chain chain) throws IOException {
					Request request = chain.request();
					Response response = chain.proceed(request);
					if (response.code()==401) {
						response.close();
						
						int tryCount = 1;
						while (tryCount < 4) {
							tryCount++;
							newAccessToken = accessTokenService.fetchAccessToken();
							if (newAccessToken!=null) {
								return chain.proceed(
										request
										.newBuilder()
										.header("Authorization", "Bearer " + newAccessToken)
										.header("Content-Type", "application/x-www-form-urlencoded")
										.method(request.method(), request.body())
										.build());
							}
							try {
								TimeUnit.MINUTES.sleep((long) Math.pow(4, tryCount));
							} catch (Exception e) {}
							
						}
						
						
					}else if (response.code()!=404){
						int tryCount = 1;
						while (response.code()!=200 && tryCount < 4) {
							LOG.info("Intercepted a failed request with http status code {}.Retrying for {} time.",response.code(), tryCount);
							tryCount++;
				            // retry the request
				            response.close();
				            try {
								TimeUnit.MINUTES.sleep((long) Math.pow(4, tryCount));
							} catch (Exception e) {}
				            if (response.code()==401) {
								response.close();
								newAccessToken = accessTokenService.fetchAccessToken();
								return chain.proceed(
										request
										.newBuilder()
										.header("Authorization", "Bearer " + newAccessToken)
										.header("Content-Type", "application/x-www-form-urlencoded")
										.method(request.method(), request.body())
										.build());
							}else {
								response = chain.proceed(request);
							}
				            }
						}else {
							response = chain.proceed(request);
						}
					return response;
					}
				})
			.connectTimeout(240, TimeUnit.SECONDS)
	        .writeTimeout(240, TimeUnit.SECONDS)
	        .readTimeout(240, TimeUnit.SECONDS)
	        .connectionPool(new ConnectionPool(3,5,TimeUnit.SECONDS))
			.build();

	public OkHttpClient getClient() {
		return client;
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