package c12
package l05

import org.apache.spark.SparkContext
import org.apache.spark.sql.SparkSession

import java.io.File

class LoadHadoop {
  val hadoop_home = "C:\\hadoop\\hadoop-3.2.2"
  System.setProperty("hadoop.home.dir", hadoop_home)
  System.load(hadoop_home + "/bin/hadoop.dll")
}

class StartSparkSQL extends LoadHadoop {
  val ss = SparkSession
    .builder
    .master("local")
    .getOrCreate()
  val localProjectPath = new File("").getAbsolutePath()
  val df = ss.read
    //姓名,学号,班级,性别,生日,手机号,住址
    .schema("name STRING, no STRING, cls STRING, gender STRING, birthday STRING, phone STRING, loc STRING")
    .option("header", "false")
    .csv(localProjectPath + "/input/students.csv")
  df.createOrReplaceTempView("students")
  df.show()
}

object 男女生人数 extends StartSparkSQL {
  def main(args: Array[String]): Unit = {
    // 函数式
    df.groupBy("gender").count().show()

    // sql
    ss.sql("select gender, count(*) from students group by gender")
      .show()
  }
}

object 各班男女生人数 extends StartSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql("select cls,gender,count(*) from students group by cls,gender")
      .show()
  }
}

object 求出生年月日最大值 extends StartSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql("select max(birthday) from students")
      .show()
  }
}

object 求所有男生中成绩最高分 extends StartSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql("select max(score) from students where gender='男'")
      .show()
  }
}

object 求学生中出现的所有姓氏 extends StartSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql("select distinct(substr(name, 0,1)) from students")
      .show()
  }
}


object 求手机号能被3整除的所有不同值 extends StartSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql("select distinct(phone) from students where phone%3=0")
      .show()
  }
}

object 求平均年龄 extends StartSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql("select avg(2026-int(year(birthday))) from students")
      .show()
  }
}

object 求所有学生生日年月日乘积的均值 extends StartSparkSQL {
  def main(args: Array[String]): Unit = {
    ss.sql("select avg(int(year(birthday))*int(month(birthday))*int(day(birthday))) from students")
      .show()
  }
}


