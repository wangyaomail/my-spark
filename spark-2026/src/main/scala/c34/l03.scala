package c34
package l03

import org.apache.spark.{HashPartitioner, RangePartitioner, SparkContext}

class BaseSpark {
  val hadoop_home = "C:\\hadoop\\hadoop-3.2.2"
  System.setProperty("hadoop.home.dir", hadoop_home)
  System.load(hadoop_home + "/bin/hadoop.dll")
  val sc = new SparkContext("local", "myapp", System.getenv("SPARK_HOME"))
  sc.setLogLevel("ERROR")
}


object 分区1 extends BaseSpark {
  def main(args: Array[String]): Unit = {
    var rdd1 = sc.makeRDD(List(1,2,3,4))
    println(rdd1.collect().toList)
    var rdd2 = sc.parallelize(List(1,2,3,4))
    println(rdd2.collect().toList)
    var rdd3 = sc.makeRDD(List(1,2,3,4), 2)
    println(rdd3.collect().toList)
    rdd1.foreachPartition(x=>{
      println("分区",x.toList)
    })
    rdd2.foreachPartition(x=>{
      println("分区",x.toList)
    })
    rdd3.foreachPartition(x=>{
      println("分区",x.toList)
    })
    println("分3个区")
    var rdd4 = sc.makeRDD(List(1,2,3,4), 3)
    rdd4.foreachPartition(x=>{
      println("分区",x.toList)
    })
    println("分4个区")
    var rdd5 = sc.makeRDD(List(1,2,3,4), 4)
    rdd5.foreachPartition(x=>{
      println("分区",x.toList)
    })
    println("分5个区")
    var rdd6 = sc.makeRDD(List(1,2,3,4), 5)
    rdd6.foreachPartition(x=>{
      println("分区",x.toList)
    })
    println("分10个区")
    var rdd7 = sc.makeRDD(List(1,2,3,4), 10)
    rdd7.foreachPartition(x=>{
      println("分区",x.toList)
    })
  }
}

object 分区2 extends BaseSpark {
  def main(args: Array[String]): Unit = {
    var rdd1 = sc.makeRDD(List(1,2,3,4,5,6),3)
    rdd1.mapPartitions(x=>{
      x.map(_+1)
    }).foreachPartition(x=>println("分区",x.toList))
    rdd1.map(_+1).foreachPartition(x=>println("分区",x.toList))
    rdd1.mapPartitionsWithIndex((idx,x)=>{
      x.map(y=>(y+1,idx))
    }).foreachPartition(x=>println("分区",x.toList))
  }
}

object 分区3 extends BaseSpark {
  def main(args: Array[String]): Unit = {
    var rdd1 = List(5,2,1,6,4,3)
    var rdd2 = List("a","b","c","d","e","f")
    var rdd3 = rdd1.zip(rdd2)
    println(rdd3)
    var rdd4 = sc.makeRDD(rdd3)
    rdd4.partitionBy(new RangePartitioner(3,rdd4))
      .mapPartitionsWithIndex((idx,x)=>{
        x.map(y=>(y,"分区号："+idx))
      }).foreachPartition(x=>println(x.toList))
    rdd4.partitionBy(new HashPartitioner(2))
      .mapPartitionsWithIndex((idx,x)=>{
        x.map(y=>(y,"分区号："+idx))
      }).foreachPartition(x=>println(x.toList))
  }
}

object 分区4 extends BaseSpark {
  def main(args: Array[String]): Unit = {
    var rdd1 = sc.makeRDD(List(5,2,1,6,4,3),6)
    rdd1.foreachPartition(x=>{
      println("分区",x.toList)
    })
    println("coalesce后")
    rdd1.coalesce(3).foreachPartition(x=>{
      println("分区",x.toList)
    })
    println("repartition3后")
    rdd1.repartition(3).foreachPartition(x=>{
      println("分区",x.toList)
    })
    println("repartition10后")
    rdd1.repartition(10).foreachPartition(x=>{
      println("分区",x.toList)
    })

  }
}

// cat x.txt y> .txt
// cat toas | head 10