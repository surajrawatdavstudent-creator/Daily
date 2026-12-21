package local.daybook.planner;
import java.time.LocalDate;
public class PlanTest {
 public static void main(String[] args){
  LocalDate d=LocalDate.parse("2026-12-21");
  assert new Plan(d,0).key.equals("2026-12-21");
  assert !new Plan(d,0).key.equals(new Plan(d.plusDays(4),0).key);
  assert new Plan(d,1).title.equals("21 Dec – 27 Dec 2026");
  assert new Plan(d,2).title.equals("1 Dec – 31 Dec 2026");
  for(int i=0;i<4000;i++,d=d.plusDays(1)){
   Plan day=new Plan(d,0),w=new Plan(d,1),m=new Plan(d,2);
   assert !day.key.equals(w.key)&&!day.key.equals(m.key)&&!w.key.equals(m.key);
   assert w.key.equals(new Plan(d.plusDays(1),1).key)==(d.getDayOfWeek().getValue()!=7);
   assert m.key.equals(new Plan(d.plusDays(1),2).key)==(d.getDayOfMonth()!=d.lengthOfMonth());
   assert m.end.getDayOfMonth()==d.lengthOfMonth();
  }
  MonthData m=new MonthData(LocalDate.parse("2024-02-01"),LocalDate.parse("2024-02-04"));
  assert m.days==29 && m.elapsed==4 && m.ceiling()==8;
  for(int j=0;j<10;j++)m.add(1,"Read",true);
  m.add(2,"read",false);m.add(4,"READ",true);
  assert m.tasks.size()==1 && m.count==11 && m.total==10 && m.peak==10 && m.ceiling()==12 && m.average()==2.5;
  assert new MonthData(d,d.minusMonths(1)).elapsed==0;
  assert new MonthData(d,d.plusMonths(1)).elapsed==d.lengthOfMonth();
  System.out.println("4000 dates passed");
 }
}
