package c34
package l07

import org.apache.spark.SparkContext
import org.apache.spark.sql.SparkSession
import org.apache.spark.sql.streaming.Trigger
import org.apache.spark.storage.StorageLevel
import org.apache.spark.streaming.{Seconds, StreamingContext}

import java.io.{BufferedReader, File, InputStreamReader, PrintStream}
import java.net.{ServerSocket, Socket}
import java.text.SimpleDateFormat
import scala.util.Random
import scala.util.control.Breaks
import scala.util.control.Breaks.breakable

object 基础服务器 {
  def main(args: Array[String]): Unit = {
    val errors = Array("warn", "error", "info", "debug")
    val rand = new Random
    var ss = new ServerSocket(7777)
    while (true) {
      println("server ready.")
      val s = ss.accept
      s.setSoTimeout(1)
      val ps = new PrintStream(s.getOutputStream)
      for (i <- 0 until 100) {
        val msg = errors(rand.nextInt(4)) + ":" + i
        ps.println(msg)
        println(msg)
        Thread.sleep(100)
      }
      ps.println("goodbye")
      println("goodbye")
      s.close()
    }
  }
}

object 基础客户端 {
  def main(args: Array[String]): Unit = {
    val s = new Socket("localhost", 7777)
    val br = new BufferedReader(new InputStreamReader(s.getInputStream))
    breakable {
      while (true) {
        val line = br.readLine.trim
        println(line)
        if ("goodbye" == line) {
          Breaks.break()
        }
      }
    }
    s.close()
  }
}

class LoadHadoop {
  val hadoop_home = "C:\\hadoop\\hadoop-3.2.2";
  System.setProperty("hadoop.home.dir", hadoop_home);
  System.load(hadoop_home + "/bin/hadoop.dll");
  val localProjectPath = new File("").getAbsolutePath();
}

object 基本SparkStreaming extends LoadHadoop {
  def main(args: Array[String]): Unit = {
    val sc = new SparkContext("local[2]", "myapp", System.getenv("SPARK_HOME"))
    sc.setLogLevel("ERROR")
    val ssc = new StreamingContext(sc, Seconds(1))
    val lines = ssc.socketTextStream("localhost", 7777, StorageLevel.MEMORY_ONLY)
    lines.filter(_.contains("error")).print()
    lines.filter(_.contains("warn")).print()
    ssc.start()
    ssc.awaitTermination()
    ssc.stop()
  }
}

object 基本StructuredSparkStreaming extends LoadHadoop {
  def main(args: Array[String]): Unit = {
    val ss = SparkSession.builder
      .master("local[1]")
      .getOrCreate()
    ss.sparkContext.setLogLevel("ERROR")
    val lines = ss.readStream
      .format("socket")
      .option("host", "localhost")
      .option("port", 7777)
      .load()
    val query = lines
      .toDF()
      .filter(_.toString().contains("error"))
      .writeStream
      .outputMode("append")
      .format("console")
      .trigger(Trigger.ProcessingTime("1 seconds"))
      .start()
    query.awaitTermination()
  }
}

class GenRandomStudents {
  def readSrcFile(filename:String) = {
    scala.io.Source
      .fromFile("input/students/"+filename, "UTF-8")
      .getLines()
      .filter(_.length > 0)
      .toArray
  }
  val familyNames = readSrcFile("family_names.txt").flatMap(_.trim.split(""))
  val commonWords = readSrcFile("common_words.txt").flatMap(_.trim.split(""))
  val phoneStart = readSrcFile("phone_start.txt")
  val citys = readSrcFile("citys.txt")

  val rand = new Random
  var clazzs = 1.to(100).map("RB" + "%03d".format(_))
  val genders = Array("男", "女")

  def genOneStudent() = {
    val name = familyNames(rand.nextInt(familyNames.length)) + commonWords(rand.nextInt(commonWords.length)) + commonWords(rand.nextInt(commonWords.length))
    val clz = clazzs(rand.nextInt(clazzs.length))
    val no = clz + "%02d".format(rand.nextInt(100))
    val gender = genders(rand.nextInt(genders.length))
    val sdf = new SimpleDateFormat("yyyy-MM-dd")
    val birthday = sdf.format(sdf.parse("2000-01-01").getTime +  24l * 3600 * 1000 * rand.nextInt(3 * 365))
    val phone = phoneStart(rand.nextInt(phoneStart.length)) + "%08d".format(rand.nextInt(100000000))
    val loc = citys(rand.nextInt(citys.length)) + "%03d".format(rand.nextInt(1000)) + "号"
    val score = rand.nextInt(100)
    Array(name, no, clz, gender, birthday, phone, loc, score).mkString("\t")
  }
}

object 随机生成学生信息 extends GenRandomStudents {
  def main(args: Array[String]): Unit = {
    var ss = new ServerSocket(7777)
    while (true) {
      println("server ready")
      val s = ss.accept
      s.setSoTimeout(1)
      val ps = new PrintStream(s.getOutputStream)
      breakable {
        for (i <- 0 until 10) {
          val msg = genOneStudent
          ps.println(msg)
          println(msg)
          Thread.sleep(50)
        }
      }
      s.close()
    }
  }
}

object 统计男生和女生的总人数 extends LoadHadoop {
  def main(args: Array[String]): Unit = {
    val sc = new SparkContext("local[2]", "myapp", System.getenv("SPARK_HOME"))
    sc.setLogLevel("ERROR")
    val ssc = new StreamingContext(sc, Seconds(3))
    val lines = ssc.socketTextStream("localhost", 7777, StorageLevel.MEMORY_ONLY)
    lines.map(_.split("\t"))
      .map(x => (x(3), 1))
      .groupByKey()
      .mapValues(_.sum)
      .print()
    ssc.start()
    ssc.awaitTermination()
    ssc.stop()
  }
}

object 统计男生和女生的总人数reduce extends LoadHadoop {
  def main(args: Array[String]): Unit = {
    val sc = new SparkContext("local[2]", "myapp", System.getenv("SPARK_HOME"))
    sc.setLogLevel("ERROR")
    val ssc = new StreamingContext(sc, Seconds(3))
    val lines = ssc.socketTextStream("localhost", 7777, StorageLevel.MEMORY_ONLY)
    lines.map(_.split("\t"))
      .map(x => (x(3), 1))
      .reduceByKey(_+_)
      .print()
    ssc.start()
    ssc.awaitTermination()
    ssc.stop()
  }
}

class LoadSparkStreaming extends LoadHadoop {
  val sc = new SparkContext("local[2]", "myapp", System.getenv("SPARK_HOME"))
  sc.setLogLevel("ERROR")
  val ssc = new StreamingContext(sc, Seconds(3))
  val lines = ssc.socketTextStream("localhost", 7777, StorageLevel.MEMORY_ONLY)
    .map(_.split("\t"))
}

object 统计成绩能被7整除和不能被7整除的人数 extends LoadSparkStreaming {
  def main(args: Array[String]): Unit = {
    lines.map(x => ( if(x(7).toInt%7==0) "能整除" else "不能整除"
        , 1))
      .reduceByKey(_+_)
      .print()
    ssc.start()
    ssc.awaitTermination()
    ssc.stop()
  }
}

object 求出生年月日最大值 extends LoadSparkStreaming {
  def main(args: Array[String]): Unit = {
    lines.map(x => x(4))
      .reduce((x,y)=>if(x>y) x else y)
      .print()
    ssc.start()
    ssc.awaitTermination()
    ssc.stop()
  }
}

object 求12月出生的同学成绩最大值 extends LoadSparkStreaming {
  def main(args: Array[String]): Unit = {
    lines.map(x => (x(4),x(7)))
      .filter(_._1.contains("-12-"))
      .map(_._2)
      .reduce((x,y)=>if(x>y) x else y)
      .print()
    ssc.start()
    ssc.awaitTermination()
    ssc.stop()
  }
}

object 求12月出生的同学成绩最大值和名字 extends LoadSparkStreaming {
  def main(args: Array[String]): Unit = {
    lines.map(x => (x(4),x(7),x(0)))
      .filter(_._1.contains("-12-"))
      .reduce((x,y)=>if(x._2>y._2) x else y)
      .print()
    ssc.start()
    ssc.awaitTermination()
    ssc.stop()
  }
}

object 求学生中出现的所有姓氏 extends LoadSparkStreaming {
  def main(args: Array[String]): Unit = {
    lines.map(x => (x(0).substring(0,1),1))
      .groupByKey()
      .map(_._1)
      .print()
    ssc.start()
    ssc.awaitTermination()
    ssc.stop()
  }
}

object 手机号后四位之和等于10的去重的所有值 extends LoadSparkStreaming {
  def main(args: Array[String]): Unit = {
    lines.map(x => (x(5).substring(7).split("").map(_.toInt).sum,x(5)))
      .filter(_._1==10)
      .groupByKey()
      .mapValues(_.toList)
      .print()
    ssc.start()
    ssc.awaitTermination()
    ssc.stop()
  }
}

object 求平均年龄 extends LoadSparkStreaming {
  def main(args: Array[String]): Unit = {
    lines.map(x => (2026-x(4).substring(0,4).toDouble, 1))
      .reduce((x,y)=>(x._1+y._1, x._2+y._2))
      .map(x=>x._1/x._2)
      .print()
    ssc.start()
    ssc.awaitTermination()
    ssc.stop()
  }
}

object 求湖南省平均成绩 extends LoadSparkStreaming {
  def main(args: Array[String]): Unit = {
    lines.filter(_(6).contains("湖南"))
      .map(x => (x(7).toDouble, 1))
      .reduce((x,y)=>(x._1+y._1, x._2+y._2))
      .map(x=>x._1/x._2)
      .print()
    ssc.start()
    ssc.awaitTermination()
    ssc.stop()
  }
}


