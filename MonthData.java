package local.daybook.planner;
import java.time.LocalDate;
import java.util.*;

final class MonthData {
    final LocalDate first;
    final int days,elapsed;
    final int[] planned,done;
    final Map<String,Task> tasks=new LinkedHashMap<>();
    int peak,total,count;
    static class Task {
        final String name;
        final int[] planned=new int[31],done=new int[31];
        int total,count;
        Task(String name){this.name=name;}
    }
    MonthData(LocalDate month,LocalDate today){
        first=month.withDayOfMonth(1);
        days=first.lengthOfMonth();
        elapsed=today.isBefore(first)?0:today.isAfter(first.withDayOfMonth(days))?days:today.getDayOfMonth();
        planned=new int[days];done=new int[days];
    }
    void add(int i,String name,boolean checked){
        String key=name.trim().toLowerCase(Locale.ROOT);
        Task t=tasks.computeIfAbsent(key,k->new Task(name));
        planned[i]++;t.planned[i]++;
        if(i>=elapsed)return;
        count++;t.count++;
        if(checked){
            t.done[i]++;t.total++;total++;
            peak=Math.max(peak,++done[i]);
        }
    }
    double average(){return elapsed==0?0:(double)total/elapsed;}
    int ceiling(){return Math.max(8,((peak+3)/4)*4);}
}
