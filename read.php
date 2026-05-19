<?php
include "config.php"; 
$result = mysqli_query($connect, "SELECT * FROM mahasiswa ORDER BY id DESC");
$data = array();
while ($row = mysqli_fetch_assoc($result)) {
    $data[] = $row;
}      
echo json_encode($data);
?>