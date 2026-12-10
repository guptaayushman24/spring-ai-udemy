package prompt_engineering.prompt.JailBreaker;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component 
public class BankingTools {
  @Tool (name="get-account-balance",description="Get the current account balance for a given account ID")
  public String getAccountBalance(@ToolParam (description = "The account id to look up") String accountId){
    if ("123456".equals(accountId)){
      return "$5,0000.00";
    }

    return "Account ID not found";
  }
}
