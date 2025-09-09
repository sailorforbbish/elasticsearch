package com.brtest.javaagent.rpc.elasticsearch;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.http.Header;
import org.apache.http.HttpHost;
import org.apache.http.RequestLine;
import org.apache.http.util.EntityUtils;
import org.elasticsearch.action.ActionListener;
import org.elasticsearch.action.bulk.BulkItemResponse;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.delete.DeleteResponse;
import org.elasticsearch.action.explain.ExplainRequest;
import org.elasticsearch.action.explain.ExplainResponse;
import org.elasticsearch.action.get.GetRequest;
import org.elasticsearch.action.get.GetResponse;
import org.elasticsearch.action.get.MultiGetItemResponse;
import org.elasticsearch.action.get.MultiGetRequest;
import org.elasticsearch.action.get.MultiGetResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.search.MultiSearchRequest;
import org.elasticsearch.action.search.MultiSearchResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchType;
import org.elasticsearch.action.support.replication.ReplicationResponse.ShardInfo;
import org.elasticsearch.action.support.replication.ReplicationResponse.ShardInfo.Failure;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.ResponseListener;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.TermVectorsRequest;
import org.elasticsearch.client.core.TermVectorsResponse;
import org.elasticsearch.common.xcontent.XContentBuilder;
import org.elasticsearch.common.xcontent.XContentFactory;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.TermQueryBuilder;
import org.elasticsearch.index.reindex.BulkByScrollResponse;
import org.elasticsearch.index.reindex.DeleteByQueryRequest;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.FetchSourceContext;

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
	private RestHighLevelClient client;
	private RestClient lowLevelClient;

	private RestHighLevelClient getHighLevelClient() {
		client = new RestHighLevelClient(RestClient.builder(new HttpHost(HOST, PORT, SCHEME)));
		return client;
	}

	private RestClient getLowLevelClient() {
		lowLevelClient = RestClient.builder(new HttpHost(HOST, PORT, SCHEME)).build();
		return lowLevelClient;
	}

	/*
	 * 娴嬭瘯elasticsearch7.x
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		// TODO Auto-generated method stub
		String type = req.getParameter("type");
		resp.setContentType("text/html;charset=utf-8");
		PrintWriter out = resp.getWriter();
		String result = "";
		if ("lowAsync".equals(type)) {
			result = testLowLevelAsync();
		} else if ("lowSync".equals(type)) {
			result = testLowLevelSync();
		} else if ("13search_sync".equals(type)) {
			result = testSearchAll();
		}else if ("13search_async".equals(type)) {
			result = testSearchAllAsync();
		} else if ("12searchSome".equals(type)) {
			result = testSearchByIndex("player");
		} else if ("01putJson".equals(type)) {
			result = testPutJsonString("player", "1");
		} else if ("02putMap".equals(type)) {
			result = testPutMap("player", "2");
		} else if ("03putBean".equals(type)) {
			result = testPutBean("player", "3");
		} else if ("04putHelper".equals(type)) {
			result = testPutBuiltInHelper("player", "4");
		} else if ("05bulkPut".equals(type)) {
			result = testBulkPut("player", "5");
		} else if ("09get".equals(type)) {
			result = testGet("player", "1");
		} else if ("10getSome".equals(type)) {
			result = testMultiGet();
		} else if ("14bulkOpera".equals(type)) {
			result = testBulkOpera();
		} else if ("17update".equals(type)) {
			result = testUpdate();
		} else if ("15deleteBy".equals(type)) {
			result = testDeleteByQuery();
		} else if ("16delete".equals(type)) {
			result = testDelete("player", "3");
		} else if ("11exist".equals(type)) {
			result = testExist();
		} else if ("06tv".equals(type)) {
			result = testTermVector("player", "6");
		} else if ("07mapAsyn".equals(type)) {
			testPutMapAsync("player", "7");
		} else if ("08getAsyn".equals(type)) {
			testGetAsync("player", "7");
		} else if ("excp".equals(type)) {
			testException();
		} else if ("bulkShard".equals(type)) {
			testBulkShard("player", "5");
		} else if ("multiSearch".equals(type)) {
			result = testMultiSearch("player", "6");
		} else if ("explain".equals(type)) {
			result = testExplain("player", "5");
		} else if ("all".equals(type)) {
			out.println(testPutJsonString("player", "1"));
			out.println(testPutMap("player", "2"));
			out.println(testPutBean("player", "3"));
			out.println(testPutBuiltInHelper("player", "4"));
			out.println(testBulkPut("player", "5"));
			out.println(testTermVector("player", "6"));
			testPutMapAsync("player", "7");
			testGetAsync("player", "7");
			out.println(testGet("player", "1"));
			out.println(testMultiGet());
			out.println(testExist());
			out.println(testSearchByIndex("player"));
			out.println(testSearchAll());
			out.println(testBulkOpera());
			out.println(testDeleteByQuery());
			out.println(testDelete("player", "3"));
			out.println(testUpdate());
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
			
		
		else {
			result = "bad parameter." + "<br/>";
			result += "type=search, 搜索所有文档 " + "<br/>";
			result += "type=searchSome, 带参搜索部分文档" + "<br/> ";
			result += "type=putJson, 使用json字符串插入文档" + "<br/>";
			result += "type=putMap, 使用Map插入文档" + "<br/>";
			result += "type=putBean, 使用JavaBean插入文档" + "<br/> ";
			result += "type=putHelper, 使用内置helper插入文档 " + "<br/>";
			result += "type=bulkPut, 批量插入文档 " + "<br/>";
			result += "type=get, 查询单条文档 " + "<br/>";
			result += "type=getSome, 查询多条文档 " + "<br/>";
			result += "type=bulkOpera, 执行多种操作 " + "<br/>";
			result += "type=update, 更新文档 " + "<br/>";
			result += "type=delete, 删除单条文档 " + "<br/>";
			result += "type=deleteBy, 根据条件删除文档 " + "<br/>";
			result += "type=exist, 检查文档是否存在 " + "<br/>";
			result += "type=tv, TermVector " + "<br/>";
			result += "type=mapAsyn, 异步插入文档" + "<br/>";
			result += "type=getAsyn, 异步获取文档" + "<br/>";
			result += "type=all, 执行以上所有方法" + "<br/>";
		}
		out.print(result);

	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(req, resp);
	}

	public String testPutJsonString(String index, String id) {
		RestHighLevelClient client = getHighLevelClient();
		String json = "{" + "\"name\":\"Allen Iverson\"," + "\"height\":\"6.1\"," + "\"position\":\"SG\"" + "}";
		IndexRequest indexRequest = new IndexRequest(index).id(id).source(json, XContentType.JSON);
		IndexResponse response = null;
		try {
			response = client.index(indexRequest, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return "testPutJsonString---insert a doc into index: " + response.getIndex() + ", id: " + response.getId();
	}

	public String testPutMap(String index, String id) {
		RestHighLevelClient client = getHighLevelClient();
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("name", "Kobe Byrant");
		map.put("height", 6.6);
		map.put("position", "SG");
		IndexRequest indexRequest = new IndexRequest(index).id(id).source(map);
		IndexResponse response = null;
		try {
			response = client.index(indexRequest, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return "testPutMap---insert a doc into index: " + response.getIndex() + ", id: " + response.getId();
	}

	public void testPutMapAsync(String index, String id) {
		RestHighLevelClient client = getHighLevelClient();
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("name", "async map Kobe Byrant");
		map.put("height", 6.7);
		map.put("position", "async SG");
		IndexRequest indexRequest = new IndexRequest(index).id(id).source(map);
		client.indexAsync(indexRequest, RequestOptions.DEFAULT, new ActionListener<IndexResponse>() {

			@Override
			public void onResponse(IndexResponse indexResponse) {
				ShardInfo shardInfo = indexResponse.getShardInfo();
				if (shardInfo.getSuccessful() > 0) {
					String result = "PutMapAsync---insert a doc into index: " + indexResponse.getIndex() + ", id: "
							+ indexResponse.getId();
					System.out.println(result);
				}
				if (shardInfo.getFailed() > 0) {
					for (Failure failure : shardInfo.getFailures()) {
						String reason = failure.reason();
						System.out.println("failureReason: " + reason);
					}
				}
			}

			@Override
			public void onFailure(Exception e) {
				e.printStackTrace();
			}
		});
	}

	public String testPutBean(String index, String id) throws JsonProcessingException {
		// PlayerEntity player = new PlayerEntity();
		// player.setName("Tracy McGrady");
		// player.setHeight(6.8);
		// player.setPosition("SF");
		// ObjectMapper mapper = new ObjectMapper();
		// byte[] json = mapper.writeValueAsBytes(player);
		RestHighLevelClient client = getHighLevelClient();
		IndexRequest indexRequest = new IndexRequest(index).id(id).source("name", "Tracy McGrady", "height", 6.8,
				"position", "SF");
		IndexResponse response = null;
		try {
			response = client.index(indexRequest, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return "testPutBean---insert a doc into index: " + response.getIndex() + ", id: " + response.getId();
	}

	public String testPutBuiltInHelper(String index, String id) throws IOException {
		RestHighLevelClient client = getHighLevelClient();
		XContentBuilder source = XContentFactory.jsonBuilder().startObject().field("name", "Tim Duncan")
				.field("height", 7.1).field("position", "PF").endObject();
		IndexRequest indexRequest = new IndexRequest(index).id(id).source(source);
		IndexResponse response = null;
		try {
			response = client.index(indexRequest, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return "testPutBuiltInHelper---insert a doc into index: " + response.getIndex() + ", id: " + response.getId();
	}

	public String testBulkPut(String index, String id) throws JsonProcessingException {
		String result = "";
		// ObjectMapper mapper = new ObjectMapper();
		// byte[] player1 = mapper.writeValueAsBytes(new PlayerEntity("Shaquel
		// Oneal", 7.3, "Center"));
		// byte[] player2 = mapper.writeValueAsBytes(new PlayerEntity("Jason
		// Kidd", 6.4, "PG"));
		// byte[] player3 = mapper.writeValueAsBytes(new
		// PlayerEntity("ManualGinobily", 6.6, "SG"));
		RestHighLevelClient client = getHighLevelClient();
		BulkRequest request = new BulkRequest();
		request.add(new IndexRequest(index).id(id).source(XContentType.JSON, "field", "foo"));
		request.add(new IndexRequest(index).id(id).source(XContentType.JSON, "field", "bar"));
		request.add(new IndexRequest(index).id(id).source(XContentType.JSON, "field", "baz"));
		BulkResponse response = null;
		try {
			response = client.bulk(request, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		BulkItemResponse[] items = response.getItems();
		for (int i = 0; i < items.length; i++) {
			result += items[i];
			result += "<br/>";
		}
		return result;

	}

	public String testGet(String index, String id) {
		RestHighLevelClient client = getHighLevelClient();
		GetRequest getRequest = new GetRequest(index, id);
		GetResponse getResponse = null;
		try {
			getResponse = client.get(getRequest, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return "testGet---Get a document: " + getResponse.getSourceAsString();
	}

	public void testGetAsync(String index, String id) {
		RestHighLevelClient client = getHighLevelClient();
		GetRequest getRequest = new GetRequest(index, id);
		client.getAsync(getRequest, RequestOptions.DEFAULT, new ActionListener<GetResponse>() {
			@Override
			public void onResponse(GetResponse getResponse) {

				if (getResponse.isExists()) {
					// String index = getResponse.getIndex();
					// String id = getResponse.getId();
					// long version = getResponse.getVersion();
					String sourceAsString = getResponse.getSourceAsString();
					System.out.println("testGetAsync---Get a document: " + sourceAsString);
				} else
					System.out.println("Get Async failed.");
			}

			@Override
			public void onFailure(Exception e) {
				e.printStackTrace();
			}
		});

	}

	public String testMultiGet() {
		RestHighLevelClient client = getHighLevelClient();
		String result = "";
		MultiGetRequest request = new MultiGetRequest();
		request.add(new MultiGetRequest.Item("player", "1"));
		request.add(new MultiGetRequest.Item("player", "2"));
		request.add(new MultiGetRequest.Item("player", "3"));
		request.add(new MultiGetRequest.Item("player", "4"));
		request.add(new MultiGetRequest.Item("player", "5"));
		request.add(new MultiGetRequest.Item("player", "6"));
		request.add(new MultiGetRequest.Item("player", "7"));
		MultiGetResponse response = null;
		try {
			response = client.mget(request, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		for (MultiGetItemResponse itemResponse : response) {
			GetResponse iresponse = itemResponse.getResponse();
			if (iresponse.isExists()) {
				String json = iresponse.getSourceAsString();
				result += "testMultiGet----get document: " + json;
				result += "<br/>";
			}
		}
		return result;
	}

	public String testBulkOpera() {
		RestHighLevelClient client = getHighLevelClient();
		BulkRequest request = new BulkRequest();
		request.add(new DeleteRequest("player", "1"));
		request.add(new UpdateRequest("player", "2").doc(XContentType.JSON, "other", "test"));
		request.add(new IndexRequest("player").id("3").source(XContentType.JSON, "field", "baz"));
		BulkResponse operaResponse = null;
		try {
			operaResponse = client.bulk(request, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		BulkItemResponse[] itemResponse = operaResponse.getItems();
		String result = "testBulkOpera----get document: ";
		for (BulkItemResponse response : itemResponse) {
			String iresponse = response.getId();
			if (!(iresponse == null || iresponse.equals(""))) {
				// String json = iresponse.getSourceAsString();
				result += iresponse;
				result += "<br/>";
			}
		}
		return result;
	}

	public String testDelete(String index, String id) {
		RestHighLevelClient client = getHighLevelClient();
		DeleteRequest request = new DeleteRequest(index, id);
		DeleteResponse deleteResponse = null;
		try {
			deleteResponse = client.delete(request, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return "testDelete---delete a document with id: " + deleteResponse.getId();
	}

	public String testExist() {
		RestHighLevelClient client = getHighLevelClient();
		GetRequest getRequest = new GetRequest("player", "1");
		getRequest.fetchSourceContext(new FetchSourceContext(false));
		getRequest.storedFields("height");
		boolean exists = false;
		try {
			exists = client.exists(getRequest, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (exists)
			return " document exists";
		else
			return " document not exist";
	}

	public String testUpdate() {
		RestHighLevelClient client = getHighLevelClient();
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("name", "new Kobe Byrant");
		map.put("height", 6.6);
		map.put("position", "new SG");
		UpdateRequest request = new UpdateRequest("player", "2").doc(map);
		UpdateResponse response = null;
		try {
			response = client.update(request, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return "testUpdate---update doc to index : " + response.getIndex() + ", id : " + response.getId();
	}

	public String testTermVector(String index, String id) {
		RestHighLevelClient client = getHighLevelClient();
		TermVectorsRequest tvRequest = new TermVectorsRequest(index, id);
		tvRequest.setFields("name");
		TermVectorsResponse response = null;
		try {
			XContentBuilder docBuilder = XContentFactory.jsonBuilder().startObject().field("name", "LiLei")
					.field("height", 8.1).field("position", "PF").endObject();
			TermVectorsRequest request = new TermVectorsRequest("player", docBuilder);
			response = client.termvectors(request, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return "testTermVector---index : " + response.getIndex() + ", id : " + response.getId();
	}

	public String testDeleteByQuery() {
		RestHighLevelClient client = getHighLevelClient();
		DeleteByQueryRequest request = new DeleteByQueryRequest("player");
		request.setConflicts("proceed");
		request.setQuery(new TermQueryBuilder("name", "Kobe Byrant"));
		request.setMaxDocs(10);
		BulkByScrollResponse bulkResponse = null;
		try {
			bulkResponse = client.deleteByQuery(request, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		long totalDocs = bulkResponse.getTotal();
		long deletedDocs = bulkResponse.getDeleted();

		return "testDeleteByQuery---totalDocs:" + totalDocs + ",deletedDocs:" + deletedDocs;

	}

	public String testLowLevelAsync() throws IOException {
		// 构建请求参数
		String category = "admin";      // 替换为你要查询的分类
		Map<String, String> params = Collections.singletonMap("q", "category:" + category);
		RestClient client = getLowLevelClient();
		Request request = new Request("Get", "/player");
		request.addParameters(params);
//		Cancellable response = null;
		final String[] result = {""};

		try {
//			response = client.performRequestAsync(request, new ResponseListener() {
			client.performRequestAsync(request, new ResponseListener() {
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
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
		}


		return result.toString();
	}

	public String testLowLevelSync() throws IOException {
		RestClient client = getLowLevelClient();
		Request request = new Request("Get", "/player");
		Response response = null;

		try {
			response = client.performRequest(request);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
//			try {
//				client.close();
//			} catch (IOException e) {
//				e.printStackTrace();
//			}
		}
		RequestLine requestLine = response.getRequestLine();
		HttpHost host = response.getHost();
		int statusCode = response.getStatusLine().getStatusCode();
		Header[] headers = response.getHeaders();
		String responseBody = EntityUtils.toString(response.getEntity());
		StringBuffer resultBuffer = new StringBuffer("testSearchAll---");
		resultBuffer.append("requestLine: ");
		resultBuffer.append(requestLine.getMethod());
		resultBuffer.append("host:");
		resultBuffer.append(host);
		resultBuffer.append("responseBody:");
		resultBuffer.append(responseBody);

		return resultBuffer.toString();
	}

	public String testSearchAll() {
		RestHighLevelClient client = getHighLevelClient();
		SearchRequest searchRequest = new SearchRequest();
		SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
		searchSourceBuilder.query(QueryBuilders.matchAllQuery());
		searchRequest.source(searchSourceBuilder);
		searchRequest.indices("player*");
		searchRequest.searchType(SearchType.DFS_QUERY_THEN_FETCH);
		// searchRequest.routing("Allen".substring(0, 3));
		SearchResponse searchResponse = null;

		try {
			searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		SearchHits hits = searchResponse.getHits();
		SearchHit[] hitsArray = hits.getHits();
		String result = "testSearchAll---";
		for (SearchHit searchHit : hitsArray) {
			result += searchHit.getSourceAsString();
			result += "<br/>";
		}

		return result;
	}

	public String testSearchAllAsync() {
		RestHighLevelClient client = getHighLevelClient();
		SearchRequest searchRequest = new SearchRequest();
		SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
		searchSourceBuilder.query(QueryBuilders.matchAllQuery());
		searchRequest.source(searchSourceBuilder);
		searchRequest.indices("player*");
		searchRequest.searchType(SearchType.DFS_QUERY_THEN_FETCH);
		// searchRequest.routing("Allen".substring(0, 3));

		// 定义ActionListener处理异步查询结果
		ActionListener<SearchResponse> listener = new ActionListener<SearchResponse>() {
			@Override
			public void onResponse(SearchResponse searchResponse) {
				// 处理成功响应
				System.out.println("Total Hits: " + searchResponse.getHits().getTotalHits().value);
				searchResponse.getHits().forEach(hit -> {
					System.out.println(hit.getSourceAsString()); // 打印每个文档的JSON内容
				});
			}

			@Override
			public void onFailure(Exception e) {
				// 处理失败响应
				System.err.println("Search failed: " + e.getMessage());
			}
		};

		try {
			client.searchAsync(searchRequest, RequestOptions.DEFAULT, listener);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return "result";
	}

	public void testException() {
		RestHighLevelClient client = getHighLevelClient();
		SearchRequest searchRequest = new SearchRequest();
		SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
		// 按年龄分组聚合统计
		TermsAggregationBuilder aggregationBuilder = AggregationBuilders.terms("by_height").field("height");
		sourceBuilder.query(QueryBuilders.matchAllQuery()).aggregation(aggregationBuilder);
		searchRequest.indices("player");// 添加索引
		searchRequest.source(sourceBuilder);
		searchRequest.searchType(SearchType.DFS_QUERY_THEN_FETCH);
		SearchResponse searchResponse = null;
		try {
			searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		// 获取分组聚合后信息
		Terms terms = searchResponse.getAggregations().get("by_height");
		for (Terms.Bucket tmp : terms.getBuckets()) {
			Object key = tmp.getKey();
			long docCount = tmp.getDocCount();
			System.out.println(key + " @ " + docCount);
		}

	}

	public String testSearchByIndex(String index) throws IOException {
		RestHighLevelClient client = getHighLevelClient();
		SearchRequest searchRequest = new SearchRequest(index);
		SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
		sourceBuilder.query(QueryBuilders.rangeQuery("height").from(6.5).to(7));
		searchRequest.source(sourceBuilder);
		searchRequest.searchType(SearchType.DFS_QUERY_THEN_FETCH);
		SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
		SearchHits hits = searchResponse.getHits();
		SearchHit[] hitsArray = hits.getHits();
		String result = "testSearchByIndex---";
		for (SearchHit searchHit : hitsArray) {
			result += searchHit.getSourceAsString();
			result += "<br/>";
		}
		client.close();
		return result;
	}

	private void testBulkShard(String player, String s) {
//		BulkShardRequest bulkShardRequest = new BulkShardRequest();
	}

	private String testMultiSearch(String index, String s) {
		MultiSearchRequest multiRequest = new MultiSearchRequest();
		SearchRequest searchRequest = new SearchRequest(index);
		multiRequest.add(searchRequest);
		MultiSearchResponse multiSearchResponse = null;
		try {
			multiSearchResponse = client.multiSearch(multiRequest, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		MultiSearchResponse.Item[] items = multiSearchResponse.getResponses();
		String result = "testMultiSearch----get document: ";
		for (MultiSearchResponse.Item item : items) {
			SearchResponse searchResponse = item.getResponse();
			if (!(searchResponse == null || searchResponse.equals(""))) {
				// String json = iresponse.getSourceAsString();
				result += searchResponse;
				result += "<br/>";
			}
		}
		return result;
	}

	private String testExplain(String index, String s) {
		ExplainRequest explainRequest = new ExplainRequest(index, s);
		ExplainResponse explainResponse = null;
		try {
			explainResponse = client.explain(explainRequest, RequestOptions.DEFAULT);
			client.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		String result = "testExplain----get document: ";
		if (!(explainResponse == null || explainResponse.equals(""))) {
			// String json = iresponse.getSourceAsString();
			result += explainResponse;
			result += "<br/>";
		}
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
		test.testException();

	}

}
