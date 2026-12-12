import pl.genesis.survey.SurveyLogic;
public class LogicTest {
 public static void main(String[] args){
  assert SurveyLogic.money("Nowa ankieta 2,50 zł, 10 min")==250;
  assert SurveyLogic.money("PLN 1.25") == 125;
  assert SurveyLogic.money("2 zł lub 3 zł") == -1;
  assert SurveyLogic.money("100 punktów") == -1;
  assert SurveyLogic.minutes("5 minut") == 5;
  assert SurveyLogic.minutes("5 min lub 10 min") == -1;
  assert SurveyLogic.minutes("0 min") == -1;
  assert SurveyLogic.hourly(250,10) == 15;
  assert SurveyLogic.hourly(-1,10) == -1;
  assert SurveyLogic.parseMoney("-1") == -1;
  assert SurveyLogic.looksLikeSurvey("Nowa ankieta");
  assert SurveyLogic.name("unrelated") == null;
  System.out.println("12 assertions passed");
 }
}
