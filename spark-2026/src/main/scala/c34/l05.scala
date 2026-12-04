package c34
package l05

import org.apache.spark.sql.SparkSession

import java.io.File

class LoadHadoop {
  val hadoop_home = "C:\\hadoop\\hadoop-3.2.2"
  System.setProperty("hadoop.home.dir", hadoop_home)
  System.load(hadoop_home + "/bin/hadoop.dll")
}

class BaseSparkSQL extends LoadHadoop {
    val ss = SparkSession
      .builder
      .master("local")
      .getOrCreate()
    val localProjectPath = new File("").getAbsolutePath()
    val df = ss.read
      //姓名,学号,班级,性别,生日,手机号,住址
      .schema("name STRING, no STRING, cls STRING, gender STRING, birthday STRING, phone STRING, loc STRING, score STRING")
      .option("header", "false")
      .csv(localProjectPath + "/input/students.csv")
    df.show()
  df.createOrReplaceTempView("students")
}

object 统计男生和女生的总人数 extends BaseSparkSQL {
  def main(args: Array[String]): Unit = {
    // 函数式
    df.groupBy("gender").count().show()

    // sql
    ss.sql("select gender, count(*) from students group by gender").show()
  }
}

object 统计各班男女生人数 extends BaseSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql("select cls,gender, count(*) from students group by cls,gender").show()
  }
}

object 求出生年月日最大值 extends BaseSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql("select max(birthday) from students").show()
  }
}

object 求所有男生中成绩最高分 extends BaseSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql("select max(score) from students where gender='男'").show()
  }
}

object 求学生中出现的所有姓氏 extends BaseSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql("select distinct(substr(name,0,1)) from students").show()
  }
}

object 求手机号能被3整除的所有不同值 extends BaseSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql("select distinct(phone) from students where phone %3=0").show()
  }
}

object 平均年龄 extends BaseSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql("select avg(2026-int(year(birthday))) from students").show()
  } // month day
}
object 求所有学生生日年月日乘积的均值 extends BaseSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql("select avg(year(birthday)*month(birthday)*day(birthday)) from students").show()
  } // month day
}


object 求学生的年龄分布 extends BaseSparkSQL {
  def main(args: Array[String]): Unit = {
//    ss.sql(
//      """select t.y,count(*) from
//        |(select (2026-year(birthday)) as y from students) t
//        | group by t.y""".stripMargin).show()
//
//    ss.sql(
//      """select age,count(age) from
//        |(select (2026-year(birthday)) as age from students)
//        | group by age
//        | """.stripMargin).show()


//    ss.sql(
//      """select (2026-year(birthday)), count(*) from students
//        | group by (2026-year(birthday))
//        | """.stripMargin).show()

    ss.sql(
      """select (2026-year(birthday)) as a, count(*) from students
        | group by a
        | """.stripMargin).show()
  }
}

object 求河南省各地学生分布 extends BaseSparkSQL {
  def main(args: Array[String]): Unit = {
        ss.sql(
          """select city,count(city) from
            |(select substr(loc,4,3) as city from students
            | where substr(loc,0,2)="河南")
            | group by city
            | """.stripMargin).show()
  }
}

object 电话号码大小排序 extends BaseSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql(
      "select phone from students order by bigint(phone) desc").show()
    ss.sql(
      "select phone from students order by bigint(phone)*-1").show()
  }
}

object 按住址的长度排序学生姓名和住址 extends BaseSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql(
      "select loc from students order by length(loc)").show()
  }
}


object 架构1 extends BaseSparkSQL {
  def main(args: Array[String]): Unit = {
    df.printSchema()
    ss.sql("select gender,avg(score) from students where score>60 group by gender")
      .explain(true)

  }
}