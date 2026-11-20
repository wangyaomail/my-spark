package c12
package l03

import org.apache.spark.{HashPartitioner, RangePartitioner, SparkContext}


class Basefq {
  val hadoop_home = "C:\\hadoop\\hadoop-3.2.2"
  System.setProperty("hadoop.home.dir", hadoop_home)
  System.load(hadoop_home + "/bin/hadoop.dll")
  val sc = new SparkContext("local", "myapp", System.getenv("SPARK_HOME"))
  sc.setLogLevel("ERROR")
}


object 分区1 extends Basefq {
  def main(args: Array[String]): Unit = {
    var sobj1 = List(1,2,3,4,5,6)
    var rdd1 = sc.makeRDD(sobj1)
    var rdd2 = sc.parallelize(sobj1)
    println(rdd1.collect().toList)
    println(rdd2.collect().toList)
    var rdd3 = sc.makeRDD(sobj1, 2)
    println(rdd3.collect().toList)
    println("分区结果")
    rdd1.foreachPartition(x=>println(x.toList))
    rdd2.foreachPartition(x=>println(x.toList))
    rdd3.foreachPartition(x=>println("分区",x.toList))
  }
}

object 分区2 extends Basefq {
  def main(args: Array[String]): Unit = {
    var rdd1 = sc.makeRDD(List(1,2,3,4,5,6), 2)
    println(rdd1.collect().toList)
    println("分区结果")
    rdd1.map(_+1).foreachPartition(x=>println("map",x.toList))
    rdd1.mapPartitions(x=>{
      println("AAA")
      x.map(_+1).foreach(println("BBB",_))
      x.map(_+1)
    }).foreachPartition(x=>println("mapPartitions",x.toList))
    rdd1.mapPartitionsWithIndex((idx,x)=>{
      x.map(x=>(x+1,"分区"+idx))
    }).foreachPartition(x=>println("mapPartitionsWithIndex",x.toList))
  }
}

object 分区3 extends Basefq {
  def main(args: Array[String]): Unit = {
    var a = List(5,2,3,6,1,4)
    var b = List("a","d","e","b","c","f")
    var c = a.zip(b)
    println(c)
    var rdd1 = sc.makeRDD(c, 3)
    rdd1.foreachPartition(x=>println("map",x.toList))
    var rdd2 = sc.makeRDD(c)
    rdd2.partitionBy(new RangePartitioner(3,rdd2))
      .foreachPartition(x=>println("RangePartitioner",x.toList))
    var rdd3 = sc.makeRDD(b.zip(a))
    rdd3.partitionBy(new RangePartitioner(3,rdd3))
      .foreachPartition(x=>println("RangePartitioner",x.toList))
    rdd2.partitionBy(new HashPartitioner(3))
      .foreachPartition(x=>println("HashPartitioner",x.toList))
    rdd3.partitionBy(new HashPartitioner(3))
      .foreachPartition(x=>println("HashPartitioner",x.toList))
  }
}

object 分区4 extends Basefq {
  def main(args: Array[String]): Unit = {
    var a = List(1,2,3,4,5,6)
    var rdd1 = sc.makeRDD(a,6)
    rdd1.foreachPartition(x=>println("rdd1",x.toList))
    var rdd2 = sc.makeRDD(a,10)
    rdd2.foreachPartition(x=>println("rdd2",x.toList))
    rdd1.coalesce(3).foreachPartition(x=>println("coalesce3",x.toList))
    rdd1.coalesce(4).foreachPartition(x=>println("coalesce4",x.toList))
    rdd1.coalesce(10).foreachPartition(x=>println("coalesce10",x.toList))
    rdd1.repartition(3).foreachPartition(x=>println("repartition3",x.toList))
    rdd1.repartition(10).foreachPartition(x=>println("repartition10",x.toList))
  }
}