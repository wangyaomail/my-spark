package c12
package l02

import org.apache.spark.SparkContext

import java.io.File

object f1 {
  def main(args: Array[String]): Unit = {
    val hadoop_home = "C:\\hadoop\\hadoop-3.2.2"
    System.setProperty("hadoop.home.dir", hadoop_home)
    System.load(hadoop_home + "/bin/hadoop.dll")
    val sc = new SparkContext("local", "myapp", System.getenv("SPARK_HOME"))
    sc.setLogLevel("ERROR")
    val data_1 = sc.textFile("C:\\share\\data\\FB15K-237.2\\Release\\train.txt")
      .map(_.split("\t").toList)
      .filter(_.length==3)
    println("data_1初始数据",data_1.take(3).toList)
    var data_2 = data_1.map(x=>(x(0),x(2)))
      .groupByKey()
      .map(x=>(x._1,(1.0,x._2.toList)))
    println("data_2计算后停留数据", data_2.take(3).toList)
    var data_3 = data_2.flatMap(x=>x._2._2.map(y=>(y,x._2._1/x._2._2.length)))
      .groupByKey()
      .map(x=>(x._1,x._2.sum))
    println("data_3计算后停留数据", data_3.take(3).toList)
    var data_4 = data_3.join(data_2)
      .map(x=>(x._1,(x._2._1, x._2._2._2)))
    for(i<-Range(2,100)){
      data_4 = data_4.flatMap(x=>x._2._2.map(y=>(y,x._2._1/x._2._2.length)))
        .groupByKey()
        .map(x=>(x._1,x._2.sum))
        .join(data_2)
        .map(x=>(x._1,(x._2._1, x._2._2._2)))
        .sortBy(_._2._1, false)
      println("data_4第",i,"轮计算后停留数据", data_4.take(3).toList)
    }
    data_4.saveAsTextFile("/output/pagerank")



  }
}


