from django.db import models

# Create your models here.
class login(models.Model):
    username = models.CharField(max_length=60)
    password = models.CharField(max_length=60)
    usertype = models.CharField(max_length=60)

class doctor(models.Model):
     name = models.CharField(max_length=60)
     email = models.CharField(max_length=60)
     phno = models.CharField(max_length=60)
     pin = models.CharField(max_length=60)
     place = models.CharField(max_length=60)
     latitude = models.CharField(max_length=60)
     longtitude = models.CharField(max_length=60)
     post = models.CharField(max_length=60)
     proof = models.CharField(max_length=180)
     LOGIN = models.ForeignKey(login,on_delete=models.CASCADE)



class user(models.Model):
    LOGIN = models.ForeignKey(login,on_delete=models.CASCADE)
    name = models.CharField(max_length=60)
    email = models.CharField(max_length=60)
    phno = models.CharField(max_length=60)
    pin = models.CharField(max_length=60)
    place = models.CharField(max_length=60)
    post = models.CharField(max_length=60)
    latitude = models.CharField(max_length=60,default=1)
    longitude = models.CharField(max_length=60,default=1)


class complaint(models.Model):
    USER = models.ForeignKey(user,on_delete=models.CASCADE)
    complaint = models.CharField(max_length=60)
    cdate = models.CharField(max_length=60)
    reply = models.CharField(max_length=60)
    rdate = models.CharField(max_length=60)

class review(models.Model):
    USER = models.ForeignKey(user, on_delete=models.CASCADE)
    review = models.CharField(max_length=60)
    rdate = models.CharField(max_length=60)
    rating = models.CharField(max_length=60)
    DOCTOR = models.ForeignKey(doctor, on_delete=models.CASCADE)

class schedule(models.Model):
   starting_time  = models.CharField(max_length=60)
   ending_time  = models.CharField(max_length=60)
   date = models.CharField(max_length=60)
   status = models.CharField(max_length=60)
   token = models.CharField(max_length=200, default=1)
   DOCTOR = models.ForeignKey(doctor, on_delete=models.CASCADE)

class booking(models.Model):
    USER = models.ForeignKey(user, on_delete=models.CASCADE)
    SCHEDULE = models.ForeignKey(schedule, on_delete=models.CASCADE)
    date = models.CharField(max_length=60)
    token =models.CharField(max_length=200,default=1)
    seen = models.CharField(max_length=200,default=1)

class result(models.Model):
    USER = models.ForeignKey(user, on_delete=models.CASCADE)
    date = models.CharField(max_length=60)
    images = models.CharField(max_length=100)
    result = models.CharField(max_length=100)
    suggestion = models.CharField(max_length=100)
    sdate = models.CharField(max_length=100)





