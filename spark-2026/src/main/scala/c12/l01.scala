package c12
package l01

import org.apache.spark.SparkContext

import java.io.File

object WorldCount {
  def main(args: Array[String]): Unit = {
    val hadoop_home = "C:\\hadoop\\hadoop-3.2.2"
    System.setProperty("hadoop.home.dir", hadoop_home)
    System.load(hadoop_home + "/bin/hadoop.dll")

    val sc = new SparkContext("local", "myapp", System.getenv("SPARK_HOME"))
    sc.setLogLevel("ERROR")
    val localProjectPath = new File("").getAbsolutePath()
    val result = sc.textFile(localProjectPath + "/input/books/the_old_man_and_the_sea.txt")
      .flatMap(_.trim.split(" "))
      .map((_, 1))
      .reduceByKey(_+_)
    result.foreach(println)
    result.saveAsTextFile(localProjectPath + "/output/wordcount")
  }
}

class BaseStu {
  val hadoop_home = "C:\\hadoop\\hadoop-3.2.2"
  System.setProperty("hadoop.home.dir", hadoop_home)
  System.load(hadoop_home + "/bin/hadoop.dll")
  val sc = new SparkContext("local", "myapp", System.getenv("SPARK_HOME"))
  sc.setLogLevel("ERROR")
  val localProjectPath = new File("").getAbsolutePath()
  val data = sc.textFile(localProjectPath + "/input/students_10w.data")
    .map(_.trim.split("\t").toList)
    .filter(_.length==8)
}

object 统计男生和女生的总人数 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(x=>(x(3),1))
      .groupByKey()
      .map(x=>(x._1,x._2.size))
      .foreach(println)
  }
}

object 统计手机号是奇数和偶数的人数 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(x=>(x(5).toLong%2,1))
      .groupByKey()
      .map(x=>(x._1,x._2.size))
      .foreach(println)
  }
}

object 求出生年月日最大值 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(x=>(x(4),1))
      .sortByKey(false)
      .take(5)
      .foreach(println)
  }
}

object 求11月出生的成学绩最高的同名字 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(x=>(x(7),(x(4),x(0))))
      .filter(_._2._1.contains("-11-"))
      .sortByKey(false)
      .take(3)
      .foreach(println)
  }
}

object 求学生中出现的所有姓氏 extends BaseStu {
  def main(args: Array[String]): Unit = {
    println(data.map(x=>x(0).substring(0,1))
      .distinct().collect().toList)
  }
}

object 门牌号三位数字和等于10的去重的所有值 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(x=>x(6).takeRight(4).take(3))
      .filter(_.split("").map(_.toInt).sum==10)
      .distinct()
      .foreach(println)
  }
}

object 平均年龄 extends BaseStu {
  def main(args: Array[String]): Unit = {
    val ages = data.map(x=>2026-x(4).take(4).toInt)
    println(ages.sum().toDouble/ages.count())
  }
}

object 输出各个年龄的成绩均值 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(x=>(2026-x(4).take(4).toInt,x(7).toDouble))
      .groupByKey()
      .map(x=>(x._1,x._2.sum/x._2.size))
      .foreach(println)

  }
}

object 求学生的年龄分布 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(x=>(2026-x(4).take(4).toInt,x(7).toDouble))
      .groupByKey()
      .map(x=>(x._1,x._2.size))
      .foreach(println)
  }
}

object 按照同学们电话号码的大小排序 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(_(5)).sortBy(x=>x).foreach(println)
  }
}

object 按住址的长度排序学生姓名和住址 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(x=>(x(6).length,x(0),x(6)))
      .sortBy(x=>x._1)
      .foreach(println)
  }
}

object 索引出相同生日下同学的姓名链表 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(x=>(x(4).takeRight(5), x(0)))
      .groupByKey()
      .sortByKey()
      .map(x=>(x._1,x._2.mkString("、")))
      .foreach(println)
  }
}

object 索引湖南各市的各区链表 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(x=>(x(6).take(3),x(6).reverse.substring(4).reverse.substring(3)))
      .groupByKey()
      .filter(_._1.equals("湖南省"))
      .map(x=>(x._1,x._2.toList.distinct))
      .foreach(println)
  }
}

object 索引湖南各市的各区详细 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(x=>(x(6).reverse.substring(4).reverse))
      .filter(_.startsWith("湖南省"))
      .map(_.substring(3))
      .map(x=>{
        var citys = x.split("市")
        citys(0) += "市"
        if(citys.length<2){
          var zhous = x.split("自治州")
          if(zhous.length>1) {
            citys=zhous
            citys(0) += "自治州"
          }
        }
        citys
      })
      .filter(_.length==2)
      .map(x=>(x(0),x(1)))
      .groupByKey()
      .map(x=>(x._1,x._2.toList.distinct))
      .foreach(println)
  }
}

object 求出生日最大的5个同学的名字 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(x=>(x(4).takeRight(5),x(0)))
      .sortByKey(false)
      .take(5)
      .foreach(println)
  }
}

object 求手机号能整除3最多的三个手机号81 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(x=>x(5).toLong)
      .map(x=>{
        var cs=0
        if(x%81==0) cs = 4
        else if(x%27==0) cs = 3
        else if(x%9==0) cs = 2
        else if(x%3==0) cs = 1
        (cs, x)
      })
      .sortByKey()
      .foreach(println)
  }
}

object 求手机号能整除3最多的三个手机号递归 extends BaseStu {
  def main(args: Array[String]): Unit = {
    data.map(x=>x(5).toLong)
      .map(x=>{
        def f(x:Long):Long ={
          if(x%3==0) f(x/3)+1
          else 0
        }
        (f(x), x)
      })
      .sortByKey()
      .foreach(println)
  }
}

object 求手机号能整除3最多的三个手机号流式 extends BaseStu {
  def main(args: Array[String]): Unit = {
    var list3 = Range(1,15)
      .map(Math.pow(3,_).toLong)
      .zip(Range(1,15))
    data.map(x=>x(5).toLong)
      .map(x=>{
        var score = 0
        for(i <- list3){
          if(x%i._1==0) score=i._2
        }
        (score, x)
      })
      .sortByKey()
      .foreach(println)
  }
}