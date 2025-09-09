package  com.brtest.javaagent.rpc.elasticsearch;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.elasticsearch.action.bulk.BulkItemResponse;
import org.elasticsearch.action.bulk.BulkRequestBuilder;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.delete.DeleteResponse;
import org.elasticsearch.action.get.GetResponse;
import org.elasticsearch.action.get.MultiGetItemResponse;
import org.elasticsearch.action.get.MultiGetResponse;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchType;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.transport.TransportClient;
import org.elasticsearch.common.settings.Settings;
import org.elasticsearch.common.transport.InetSocketTransportAddress;
import org.elasticsearch.common.xcontent.XContentBuilder;
import org.elasticsearch.common.xcontent.XContentFactory;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.transport.client.PreBuiltTransportClient;

//import com.brtest.javaagent.utils.SystemEnvUtil;


public class TestEs extends HttpServlet {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static TransportClient client;

	private final static String HOST = "127.0.0.1";
	private static int PORT = 9300;
//	 private static String HOST = "192.168.0.221";
	// private static int PORT = 9300;
	 
	static {
		//修改为安装Elasticsearch服务端的cluster.name
		Settings settings = Settings.builder().put("cluster.name", "elasticsearch").put("client.transport.sniff", false).build();
		try {
			client = new PreBuiltTransportClient(settings)
					.addTransportAddress(new InetSocketTransportAddress(InetAddress.getByName(HOST), PORT));
			System.out.println("Elasticsearch connect info:" + client.toString());
		} catch (UnknownHostException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	/* 
	 * 测试elasticsearch5.x
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		// TODO Auto-generated method stub
		String type = req.getParameter("type");
		resp.setContentType("text/html;charset=utf-8");
		PrintWriter out = resp.getWriter();
		String result = "";
		if ("08search".equals(type)) {
			result = testSearch();
		} else if ("09searchSome".equals(type)) {
			result = testSearch("player", "nba");
		} else if ("01putJson".equals(type)) {
			result = testPutJsonString("player", "nba", "1");
		} else if ("02putMap".equals(type)) {
			result = testPutMap("player", "nba", "2");
		} else if ("03putBean".equals(type)) {
			result = testPutBean("player", "nba", "3");
		} else if ("04putHelper".equals(type)) {
			result = testPutBuiltInHelper("player", "nba", "4");
		} else if ("05batchPut".equals(type)) {
			result = testBulkPut("player", "laliga");
		} else if ("06get".equals(type)) {
			result = testGet("player", "nba", "1");
		} else if ("07getSome".equals(type)) {
			result = testMultiGet();
		} else if ("10update".equals(type)) {
			try {
				result = testUpdate();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (ExecutionException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
//		} else if ("13deleteAll".equals(type)) {
//			result = testDeleteAll();
		} else if ("11delete".equals(type)) {
			result = testDelete("player", "nba", "1");
//		} else if ("12deleteSome".equals(type)) {
//			result = testBatchDelete();
		} else if ("all".equals(type)) {
			out.println(testPutJsonString("player", "nba", "1"));
			out.println(testPutMap("player", "nba", "2"));
			out.println(testPutBean("player", "nba", "3"));
			out.println(testPutBuiltInHelper("player", "nba", "4"));
			out.println(testBulkPut("player", "laliga"));
//			out.println(testTermVector("player", "6"));
//			testPutMapAsync("player", "7");
//			testGetAsync("player", "7");
			out.println(testGet("player", "nba", "1"));
			out.println(testMultiGet());
			out.println(testSearch());
			out.println(testSearch("player", "nba"));
			try {
				out.println(testUpdate());
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (ExecutionException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
//			out.println(testExist());
//			out.println(testSearchByIndex("player"));
//			out.println(testSearchAll());
//			out.println(testBulkOpera());
//			out.println(testBatchDelete());
			out.println(testDelete("player", "nba", "1"));
//			out.println(testDeleteAll());

			
		}
		else {
			result = "bad parameter." + "<br/>";
			result += "type=search, 搜索所有文档 " + "<br/>";
			result += "type=searchSome, 带参搜索部分文档" + "<br/> ";
			result += "type=putJson, 使用json字符串插入文档" + "<br/>";
			result += "type=putMap, 使用Map插入文档" + "<br/>";
			result += "type=putBean, 使用JavaBean插入文档" + "<br/> ";
			result += "type=putHelper, 使用内置helper插入文档 " + "<br/>";
			result += "type=batchPut, 批量插入文档 " + "<br/>";
			result += "type=get1, 查询单条文档 " + "<br/>";
			result += "type=getSome, 查询多条文档 " + "<br/>";
			result += "type=update, 更新文档 " + "<br/>";
			result += "type=delete1, 删除单条文档 " + "<br/>";
			result += "type=deleteSome, 删除多条文档 " + "<br/>";
			result += "type=deleteAll, 删除所有文档 " + "<br/>";
		}
		out.print(result);

	}
	

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(req, resp);
	}

	public String testPutJsonString(String index, String type, String id) {
		String json = "{" + "\"name\":\"Allen Iverson\"," + "\"height\":\"6.1\"," + "\"position\":\"SG\"" + "}";
		IndexResponse response = client.prepareIndex(index, type, id).setSource(json).get();
		return "insert a doc into index: " + response.getIndex() + ", Type: " + response.getType() + ", id: "
				+ response.getId();
	}

	public String testPutMap(String index, String type, String id) {
		Map<String, Object> json = new HashMap<String, Object>();
		json.put("name", "Kobe Byrant");
		json.put("height", 6.6);
		json.put("position", "SG");
		IndexResponse response = client.prepareIndex(index, type, id).setSource(json).get();
		return "insert a doc into index: " + response.getIndex() + ", Type: " + response.getType() + ", id: "
				+ response.getId();
	}

	public String testPutBean(String index, String type, String id) throws JsonProcessingException {
		PlayerEntity player = new PlayerEntity();
		player.setName("Tracy McGrady");
		player.setHeight(6.8);
		player.setPosition("SF");
		ObjectMapper mapper = new ObjectMapper();
		byte[] json = mapper.writeValueAsBytes(player);
		IndexResponse response = client.prepareIndex(index, type, id).setSource(json).get();
		return "insert a doc into index: " + response.getIndex() + ", Type: " + response.getType() + ", id: "
				+ response.getId();
	}

	public String testPutBuiltInHelper(String index, String type, String id) throws IOException {
		XContentBuilder source = XContentFactory.jsonBuilder().startObject().field("name", "Tim Duncan")
				.field("height", 7.1).field("position", "PF").endObject();
		IndexResponse response = client.prepareIndex(index, type, id).setSource(source).get();
		return "insert a doc into index: " + response.getIndex() + ", Type: " + response.getType() + ", id: "
				+ response.getId();
	}

	public String testBulkPut(String index, String type) throws JsonProcessingException {
		String result = "";
		ObjectMapper mapper = new ObjectMapper();
		byte[] player1 = mapper.writeValueAsBytes(new PlayerEntity("Shaquel Oneal", 7.3, "Center"));
		byte[] player2 = mapper.writeValueAsBytes(new PlayerEntity("Jason Kidd", 6.4, "PG"));
		byte[] player3 = mapper.writeValueAsBytes(new PlayerEntity("Manual Ginobily", 6.6, "SG"));
		BulkRequestBuilder bulkRequest = client.prepareBulk();
		bulkRequest.add(client.prepareIndex(index, type, "1").setSource(player1));
		bulkRequest.add(client.prepareIndex(index, type, "2").setSource(player2));
		bulkRequest.add(client.prepareIndex(index, type, "3").setSource(player3));
		BulkResponse bulkResponse = bulkRequest.get();
		BulkItemResponse[] items = bulkResponse.getItems();
		for (int i = 0; i < items.length; i++) {
			result += items[i];
			result += "<br/>";
		}
		return result;

	}

	public String testGet(String index, String type, String id) {
		GetResponse response = client.prepareGet(index, type, id).get();
		return "Get a document: " + response.getSourceAsString();
	}

	public String testMultiGet() {
		String result = "";
		MultiGetResponse multiGetItemResponses = client.prepareMultiGet().add("player", "nba", "2", "3", "4")
				.add("player", "laliga", "1", "2", "3").get();

		for (MultiGetItemResponse itemResponse : multiGetItemResponses) {
			GetResponse response = itemResponse.getResponse();
			if (response.isExists()) {
				String json = response.getSourceAsString();
				result += "get document: " + json;
				result += "<br/>";
			}
		}
		return result;
	}

	public String testDelete(String index, String type, String id) {
		DeleteResponse response = client.prepareDelete(index, type, id).get();
		return "delete a document with id: " + response.getId();
	}

//	public String testBatchDelete() {
//		BulkIndexByScrollResponse response = DeleteByQueryAction.INSTANCE.newRequestBuilder(client)
//				.filter(QueryBuilders.matchQuery("position", "PG")).source("player").get();
//		long deleted = response.getDeleted();
//		return "deleted " + deleted + " documents";
//	}
//
//	public String testDeleteAll() {
//		BulkIndexByScrollResponse response = DeleteByQueryAction.INSTANCE.newRequestBuilder(client).source("player")
//				.get();
//		long deleted = response.getDeleted();
//		return "deleted " + deleted + " documents";
//	}

	public String testUpdate() throws InterruptedException, ExecutionException, IOException {
		UpdateRequest updateRequest = new UpdateRequest();
		updateRequest.index("player");
		updateRequest.type("nba");
		updateRequest.id("3");
		updateRequest.doc(XContentFactory.jsonBuilder().startObject().field("height", 6.7).endObject());
		UpdateResponse response = client.update(updateRequest).get();
		return "updated document: " + response.getId();
	}

	public String testSearch(String index, String type) {
		SearchResponse response = client.prepareSearch(index).setTypes(type)
				.setSearchType(SearchType.DFS_QUERY_THEN_FETCH).setQuery(QueryBuilders.matchQuery("position", "SG")) // Query
				.setPostFilter(QueryBuilders.rangeQuery("height").from(6.3).to(7)) // Filter
				.setFrom(0).setSize(60).setExplain(true).get();
		String result = "";
		SearchHits hits = response.getHits();
		for (SearchHit searchHit : hits) {
			result += searchHit.getSourceAsString();
			result += "<br/>";
		}
		return result;
	}

	public String testSearch() {
		String result = "search result: " + "<br/>";
		SearchResponse response = client.prepareSearch().get();
		SearchHits hits = response.getHits();
		for (SearchHit searchHit : hits) {
			result += searchHit.getSourceAsString();
			result += "<br/>";
		}
		return result;
	}

	public void close() {
		if (client != null) {
			client.close();
		}
	}

	public static void main(String[] args) throws Exception {
		TestEs test = new TestEs();
		// String result = test.testPutMap("player", "nba", "2");
		// String result = test.testPutBean("player", "nba", "3");
		// String result = test.testPutBuiltInHelper("player", "nba", "4");
		// String result = test.testBulkPut("player", "laliga");
		// System.out.println(result);
		// String result2 = test.testGet("player", "nba", "4");
		// System.out.println(result2);
		// String result2 = test.testBulkPut("player", "nba");
		// System.out.println(result2);
		String result3 = test.testMultiGet();
		System.out.println(result3);
		// String result4 = test.testSearch("player", "laliga");
		// String result5 = test.testDelete("player", "nba", "2");
		// System.out.println(result5);
		// String result6 = test.testBatchDelete();
		// System.out.println(result6);
		// test.testUpdate();
		// String result7 = test.testDeleteAll();
		// System.out.println(result7);
		// String result4 = test.testSearch();
		// System.out.println(result4);

		// test.close();
	}

}
