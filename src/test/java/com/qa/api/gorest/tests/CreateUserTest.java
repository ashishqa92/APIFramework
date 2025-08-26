package com.qa.api.gorest.tests;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.aventstack.chaintest.plugins.ChainTestListener;
import com.qa.api.base.BaseTest;
import com.qa.api.constants.AppConstants;
import com.qa.api.constants.AuthType;
import com.qa.api.manager.ConfigManager;
import com.qa.api.pojo.User;
import com.qa.api.utils.ExcelUtil;
import com.qa.api.utils.StringUtils;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class CreateUserTest extends BaseTest{
	
	private String tokenId;
	
	@BeforeClass
	public void setUpToken() {
		tokenId = "3fcd02ece1da930cb7c685937cfa654a8eeafce4859aae4607aafb4867319491";
		ConfigManager.set("bearertoken", tokenId);
	}
	
	@DataProvider
	public Object[][] getUserData() {
		return new Object[][] {
			{"Priyanka", "female", "active"},
			{"Ranjit", "male", "inactive"},
			{"Elmar", "male", "active"}
		};
	}
	
	@DataProvider
	public Object[][] getUserExcelData() {
		return ExcelUtil.readData(AppConstants.CREATE_USER_SHEET_NAME);
	}
	
	
	@Test(dataProvider = "getUserExcelData")
	public void createAUserTest(String name, String gender, String status) {
		User user = new User(null, name, StringUtils.getRandomEmailId(), gender, status);			
		
		Response response = restClient.post(BASE_URL_GOREST, GOREST_USERS_ENDPOINT, user, null, null, AuthType.BEARER_TOKEN, ContentType.JSON);
		Assert.assertEquals(response.jsonPath().getString("name"), name);
		Assert.assertEquals(response.jsonPath().getString("gender"), gender);
		Assert.assertEquals(response.jsonPath().getString("status"), status);
		Assert.assertNotNull(response.jsonPath().getString("id"));
		
		ChainTestListener.log("user id :::: "+ response.jsonPath().getString("id"));
	}
	
	
	@Test(enabled = true)
	public void createAUserTestWithJsonString() {

		String emailId = StringUtils.getRandomEmailId();
		String userJson = "{\n"
				+ "\"name\": \"testeruser\",\n"
				+ "\"email\": \""+emailId+"\",\n"
				+ "\"gender\": \"male\",\n"
				+ "\"status\": \"active\"\n"
				+ "}";
		
		Response response = restClient.post(BASE_URL_GOREST, GOREST_USERS_ENDPOINT, userJson, null, null, AuthType.BEARER_TOKEN, ContentType.JSON);
		Assert.assertEquals(response.jsonPath().getString("name"), "testeruser");
		Assert.assertNotNull(response.jsonPath().getString("id"));	
	}
	
	
	@Test(enabled = true)
	public void createAUserTestWithJsonfile() {

		File userFile = new File("./src/test/resources/jsons/user.json");
		Response response = restClient.post(BASE_URL_GOREST, GOREST_USERS_ENDPOINT, userFile, null, null, AuthType.BEARER_TOKEN, ContentType.JSON);
		Assert.assertEquals(response.jsonPath().getString("name"), "Tom");
		Assert.assertNotNull(response.jsonPath().getString("id"));	
	}
	
	@Test(enabled = true)
	public void createAUserTestWithJsonFileAsString() throws IOException {
		
		String emailId = StringUtils.getRandomEmailId();
		
		String rawJson = new String(Files.readAllBytes(Paths.get("./src/test/resources/jsons/user.json")));
		String updatedJson = rawJson.replace("{{email}}", emailId);
		
		Response response = restClient.post(BASE_URL_GOREST, GOREST_USERS_ENDPOINT, updatedJson, null, null, AuthType.BEARER_TOKEN, ContentType.JSON);
		Assert.assertEquals(response.jsonPath().getString("name"), "Tom");
		Assert.assertNotNull(response.jsonPath().getString("id"));	
	}

}
