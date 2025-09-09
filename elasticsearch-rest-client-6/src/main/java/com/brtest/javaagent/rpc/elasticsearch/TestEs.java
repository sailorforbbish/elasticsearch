package com.brtest.javaagent.rpc.elasticsearch;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Collections;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.http.Header;
import org.apache.http.HttpHost;
import org.apache.http.RequestLine;
import org.apache.http.util.EntityUtils;
import org.elasticsearch.action.ActionListener;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchType;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.ResponseListener;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.rest.RestStatus;
import org.elasticsearch.search.builder.SearchSourceBuilder;

//import com.brtest.javaagent.utils.SystemEnvUtil;

public class TestEs extends HttpServlet {

	private static final long serialVersionUID = 1L;
	// private static String host = (String)
	// CustomizedPropertyConfigurer.getContextProperty("ElasticSearchIP");
	private final static String HOST = "127.0.0.1";
//	private final static String HOST = SystemEnvUtil.getEnv("ES_SERVICE_HOST");
	// private static int port = Integer
	// .valueOf((String)
	// CustomizedPropertyConfigurer.getContextProperty("ElasticSearchPort"));
	private final static int PORT = 9200;
	private final static String SCHEME = "http";
	private RestClient client;
	private RestHighLevelClient highClient;

	private RestClient getClient() {
		client = RestClient.builder(new HttpHost(HOST, PORT, SCHEME)).build();
		return client;
	}

	private RestHighLevelClient getHighLevelClient() {
		highClient = new RestHighLevelClient(RestClient.builder(new HttpHost(HOST, PORT, SCHEME)));
		return highClient;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		// TODO Auto-generated method stub
		String type = req.getParameter("type");
		resp.setContentType("text/html;charset=utf-8");
		PrintWriter out = resp.getWriter();
		String result = "";
		if ("lowSync".equals(type)) {
			result = testSearchByIndex("player");
		} else if ("lowAsync".equals(type)) {
			result = testSearchAsyncByIndex("player");
		} else if ("highSync".equals(type)) {
			result = testHighLevelSync("player");
		} else if ("highAsync".equals(type)) {
			result = testHighLevelAsync("player");
		}
//		}else if ("all2".equals(type)) {
//			out.println(testBulkOpera());
//			out.println(testDeleteByQuery());
//
//		}else if ("all3".equals(type)) {
////			out.println(testBulkOpera());
////			out.println(testDeleteByQuery());
//			out.println(testDelete("player", "7"));
//			out.println(testUpdate());
//
//		}


		out.print(result);

	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(req, resp);
	}

	public String testSearchByIndex(String index) throws IOException {
		// 构建请求参数
		String category = "admin";      // 替换为你要查询的分类
		Map<String, String> params = Collections.singletonMap("q", "category:" + category);
		RestClient client = getClient();
		Response response = null;
		try {
			response = client.performRequest("Get", "/player", params);
			client.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return response.toString();
	}

	public String testHighLevelSync(String index) throws IOException {
		RestHighLevelClient client = getHighLevelClient();
		SearchRequest searchRequest = new SearchRequest();
		SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
		searchSourceBuilder.query(QueryBuilders.matchAllQuery());
		searchRequest.source(searchSourceBuilder);
		searchRequest.indices("player*");
		searchRequest.searchType(SearchType.DFS_QUERY_THEN_FETCH);
		SearchResponse response = null;
		try {
			response = client.search(searchRequest);
			client.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return response.toString();
	}

	public String testSearchAsyncByIndex(String index) throws IOException {
		RestClient client = getClient();
		Response response = null;
		final String[] result = {""};

		try {
			client.performRequestAsync("Get", "/player", new ResponseListener() {
				@Override
				public void onSuccess(Response response) {
					RequestLine requestLine = response.getRequestLine();
					HttpHost host = response.getHost();
					int statusCode = response.getStatusLine().getStatusCode();
					Header[] headers = response.getHeaders();
					String responseBody = null;
					try {
						responseBody = EntityUtils.toString(response.getEntity());
					} catch (IOException e) {
						e.printStackTrace();
					}
					StringBuffer resultBuffer = new StringBuffer("testSearchAll---");
					resultBuffer.append("requestLine: ");
					resultBuffer.append(requestLine.getMethod());
					resultBuffer.append("host:");
					resultBuffer.append(host);
					resultBuffer.append("responseBody:");
					resultBuffer.append(responseBody);
					result[0] = resultBuffer.toString();
				}

				@Override
				public void onFailure(Exception exception) {
					exception.printStackTrace();
				}
			});
//			client.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "";
	}

	public String testHighLevelAsync(String index) throws IOException {
		RestHighLevelClient client = getHighLevelClient();
		SearchRequest searchRequest = new SearchRequest(index);
		SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
		sourceBuilder.query(QueryBuilders.rangeQuery("height").from(6.5).to(7));
		searchRequest.source(sourceBuilder);
		searchRequest.searchType(SearchType.DFS_QUERY_THEN_FETCH);
		client.searchAsync(searchRequest, new ActionListener<SearchResponse>() {

			public void onResponse(SearchResponse searchResponse) {
				RestStatus restStatus = searchResponse.status();
				System.out.println(restStatus.getStatus());
			}

			public void onFailure(Exception e) {
				e.printStackTrace();
			}
		});
		String result = "testSearchByIndex---";
		return result;
	}

	public static void main(String[] args) throws Exception {
		TestEs test = new TestEs();
		// System.out.println(test.testPutJsonString("player", "1"));
		// System.out.println(test.testPutMap("player", "2"));
		// System.out.println(test.testPutBean("player", "3"));
		// System.out.println(test.testPutBuiltInHelper("player", "4"));
		// System.out.println(test.testBulkPut("player", "5"));
		// System.out.println(test.testTermVector("player", "6"));
		// test.testPutMapAsync("player", "7");
		// test.testGetAsync("player", "7");
		// System.out.println(test.testGet("player", "1"));
		// System.out.println(test.testMultiGet());
		// System.out.println(test.testExist());
		// System.out.println(test.testSearchByIndex("player"));
		// System.out.println(test.testSearchAll());
		// System.out.println(test.testBulkOpera());
		// System.out.println(test.testDeleteByQuery());
		// System.out.println(test.testDelete("player", "1"));
		// System.out.println(test.testUpdate());
//		test.testException();

	}

}
